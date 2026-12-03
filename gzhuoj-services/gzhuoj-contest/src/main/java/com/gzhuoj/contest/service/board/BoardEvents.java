package com.gzhuoj.contest.service.board;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.*;

@Component
public class BoardEvents {
    private record Listener(int contest, SseEmitter stream) {}
    private final Set<Listener> listeners = ConcurrentHashMap.newKeySet();
    private final ThreadPoolExecutor sender = new ThreadPoolExecutor(1,1,0,TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(128), new ThreadPoolExecutor.DiscardPolicy());

    public SseEmitter open(int contest) {
        // Reconnect periodically so gateway authentication and contest access are rechecked.
        SseEmitter emitter=new SseEmitter(60000L);
        Listener listener=new Listener(contest,emitter);
        listeners.add(listener);
        emitter.onCompletion(()->listeners.remove(listener));
        emitter.onTimeout(()->{listeners.remove(listener);emitter.complete();});
        emitter.onError(e->listeners.remove(listener));
        send(listener,"ready");
        return emitter;
    }
    public void changed(int contest) {
        sender.execute(()->{
            for (Listener listener:listeners) if (listener.contest()==contest) send(listener,"changed");
        });
    }
    private void send(Listener listener,String name) {
        try { listener.stream().send(SseEmitter.event().name(name).data("1")); }
        catch(IOException | IllegalStateException e) {listeners.remove(listener);}
    }
    @PreDestroy
    void stop() {sender.shutdownNow();listeners.forEach(l->l.stream().complete());}
}
