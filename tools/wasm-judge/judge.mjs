// All source and headers live in the compiler's virtual filesystem.
import { Worker, isMainThread, workerData, parentPort } from 'node:worker_threads'
import { performance } from 'node:perf_hooks'
import { randomFillSync } from 'node:crypto'

const MAX_OUTPUT = 1024 * 1024
const encoder = new TextEncoder()
const decoder = new TextDecoder()
function compileOrRun(data, timeout) {
  return new Promise((resolve, reject) => {
    const worker = new Worker(new URL(import.meta.url), { workerData: data, stdout: true, stderr: true })
    worker.stdout.resume()
    worker.stderr.resume()
    let done = false
    function finish(result, error) {
      if (done) return
      done = true
      clearTimeout(timer)
      worker.terminate()
      error ? reject(error) : resolve(result)
    }
    const timer = setTimeout(() => finish({ status: 10, message: '评测进程未能按时启动或结束' }), timeout)
    worker.on('message', result => {
      if (result.ready) {
        clearTimeout(timer)
        timer.refresh()
        worker.postMessage('start')
        evalTimer = setTimeout(() => finish({status:3, ms:data.timeMs}), data.timeMs)
      } else finish(result)
    })
    let evalTimer
    worker.once('error', error => finish(null, error))
    worker.once('exit', code => {
      clearTimeout(evalTimer)
      if (!done) finish(null, new Error('Worker exited: ' + code))
    })
  })
}

async function compile({ code, language, memoryMb }) {
  const {runClang, Exit} = await import('@yowasp/clang')
  const isCpp = language === 1
  const file = isCpp ? 'main.cpp' : 'main.c'
  let diagnostics = ''
  const log = bytes => { if (bytes && diagnostics.length < 4000) diagnostics += decoder.decode(bytes).slice(0,4000 - diagnostics.length) }
  const headers = ['algorithm','array','bitset','cassert','cctype','cerrno','chrono','cmath','complex','cstdio','cstdlib','cstring','deque','functional','iomanip','iostream','limits','list','map','memory','numeric','queue','random','set','sstream','stack','string','tuple','type_traits','unordered_map','unordered_set','utility','vector']
  const files = { [file]:code, bits: { 'stdc++.h': headers.map(h => '#include <'+h+'>').join('\n') } }
  let result
  try {
    result = await runClang([isCpp?'clang++':'clang',isCpp?'-std=c++17':'-std=c17','-O2',...(isCpp?['-fno-exceptions']:[]),'-I.',file,'-o','main.wasm'], files, {stderr:log, stdout:log})
  } catch(error) {
    if (!(error instanceof Exit)) throw error
    return {status:7,message:diagnostics || '编译或链接失败'}
  }
  if (!result?.['main.wasm']) return {status:7,message:diagnostics || '编译器未生成可执行模块'}
  // Apply an actual linear-memory maximum and distinguish a denied memory.grow from an ordinary trap.
  const wabt = await (await import('wabt')).default()
  const original = wabt.readWasm(result['main.wasm'], {readDebugNames:false})
  let wat = original.toText({foldExprs:false, inlineExport:false})
  original.destroy()
  const memory = /\(memory \(;0;\) (\d+)(?: \d+)?\)/
  const minimum = Number(wat.match(memory)?.[1])
  if (!Number.isInteger(minimum)) throw new Error('缺少可限制的线性内存')
  if (minimum > memoryMb * 16) return {status:4,message:'初始线性内存超过题目限制'}
  const symbol = '$oj_checked_grow'
  wat = wat.replace(memory, '(memory (;0;) '+minimum+' '+(memoryMb*16)+')')
    .replace(/^(\s*)memory\.grow\s*$/gm, (_,indent)=>indent+'call '+symbol)
  const end = wat.lastIndexOf(')')
  wat = wat.slice(0,end) + `
    (global $oj_denied (export "__gzhuoj_memory_denied") (mut i32) (i32.const 0))
    (func ${symbol} (param i32) (result i32) (local i32)
      local.get 0 memory.grow local.tee 1 i32.const -1 i32.eq
      if i32.const 1 global.set $oj_denied unreachable end local.get 1)
  )`
  const limited = wabt.parseWat('judge.wat',wat)
  try { limited.validate(); return { binary:limited.toBinary({}).buffer } } finally { limited.destroy() }
}

async function execute({binary,input}) {
  let instance, exitCode, outputSize=0, outSize=0, overflow=false
  const out=Buffer.alloc(MAX_OUTPUT)
  const inputBytes=encoder.encode(input)
  let offset=0
  const mem=()=>new Uint8Array(instance.exports.memory.buffer)
  const view=()=>new DataView(instance.exports.memory.buffer)
  const u32=(p,v)=>view().setUint32(p,v,true)
  function stream(fd, iovs, count, dest, reading) {
    if (reading ? fd!==0 : fd!==1 && fd!==2) return 8
    let transferred=0
    for(let i=0;i<count;i++) {
      const ptr=view().getUint32(iovs+i*8,true), len=view().getUint32(iovs+i*8+4,true)
      if (reading) {
        const n=Math.min(len,inputBytes.length-offset)
        mem().set(inputBytes.subarray(offset,offset+n),ptr)
        offset+=n; transferred+=n
      } else {
        outputSize+=len
        if (outputSize>MAX_OUTPUT) {overflow=true; throw Error('output limit')}
        if (fd===1 && len) {out.set(mem().subarray(ptr,ptr+len),outSize);outSize+=len}
        transferred+=len
      }
    }
    u32(dest,transferred);return 0
  }
  const wasi = {
    fd_read:(...args)=>stream(...args,true),fd_write:(...args)=>stream(...args,false),
    proc_exit:code=>{exitCode=code;throw Error('exit')},
    args_sizes_get:(a,b)=>{u32(a,0);u32(b,0);return 0},args_get:()=>0,
    environ_sizes_get:(a,b)=>{u32(a,0);u32(b,0);return 0},environ_get:()=>0,
    fd_fdstat_get:(fd,p)=>{if(fd>2)return 8;mem().fill(0,p,p+24);mem()[p]=2;return 0},
    random_get:(p,n)=>{randomFillSync(mem().subarray(p,p+n));return 0},
    clock_time_get:(id,precision,p)=>{view().setBigUint64(p,BigInt(Date.now())*1000000n,true);return 0}
  }
  const module=await WebAssembly.compile(binary)
  // Unsupported WASI operations return ENOSYS. No filesystem, process or socket handles are provided.
  instance=await WebAssembly.instantiate(module,{wasi_snapshot_preview1:new Proxy(wasi,{get:(obj,k)=>Object.hasOwn(obj,k)?obj[k]:()=>52})})
  parentPort.postMessage({ready:true})
  await new Promise(resolve=>parentPort.once('message',resolve))
  const start=performance.now()
  let status=0
  try {instance.exports._start()} catch(err) {
    status=overflow ? 5 : instance.exports.__gzhuoj_memory_denied.value ? 4 : exitCode===0 ? 0 : 6
  }
  return {status,ms:Math.max(1,Math.ceil(performance.now()-start)),memory:instance.exports.memory.buffer.byteLength/1024,
    output:status===0 ? out.toString('utf8',0,outSize) : ''}
}

async function judge(job) {
  const compiled=await compileOrRun({phase:'compile',...job, cases:undefined},60000)
  if(!compiled.binary) return compiled
  let ms=0,memory=0
  for(const [i,c] of job.cases.entries()) {
    const r=await compileOrRun({binary:compiled.binary,input:c.input,timeMs:job.timeMs},15000+job.timeMs)
    ms=Math.max(ms,r.ms||0);memory=Math.max(memory,r.memory||0)
    let status=r.status
    if(status===0 && r.ms>job.timeMs) status=3
    if(status===0 && r.output.replace(/\r\n/g,'\n').trimEnd()!==c.output.replace(/\r\n/g,'\n').trimEnd())
      status=r.output.trim().split(/\s+/).join(' ')===c.output.trim().split(/\s+/).join(' ') ? 1 : 2
    if(status!==0) return {status,ms,memory,message:r.message || '测试点 '+(i+1)}
  }
  return {status:0,ms,memory,message:'通过全部 '+job.cases.length+' 个测试点'}
}
if(isMainThread) {
  try {
    let bytes=[]
    for await (const chunk of process.stdin) bytes.push(chunk)
    process.stdout.write(JSON.stringify(await judge(JSON.parse(Buffer.concat(bytes).toString('utf8')))))
  } catch(error) {process.stderr.write(String(error));process.stdout.write(JSON.stringify({status:10,message:'本机隔离评测器执行异常'}))}
} else parentPort.postMessage(workerData.phase==='compile' ? await compile(workerData) : await execute(workerData))
