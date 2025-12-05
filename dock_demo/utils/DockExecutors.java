package com.newland.nsdk.dock_demo.utils;


import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * This is used to manage the thread with thread pool in order to reduce the consume of thread.
 */
public class DockExecutors {
    private static ExecutorService mThreadPool = DockExecutors.newCachedThreadPool(5);
    private static ExecutorService mFixedThreadPool = Executors.newFixedThreadPool(5);
    private static boolean threadPoolRunning = true;


    private DockExecutors(){

    }

    public static boolean isThreadPoolRunning() {
        return threadPoolRunning;
    }

    public static void setThreadPoolRunning(boolean threadPoolRunning) {
        DockExecutors.threadPoolRunning = threadPoolRunning;
    }

    public static ExecutorService getThreadPoolInstance() {
        if (mThreadPool == null) {
            mThreadPool = DockExecutors.newCachedThreadPool(5);
        }
        return mThreadPool;
    }

    public static ExecutorService getFixedThreadPoolInstance() {
        return mFixedThreadPool;
    }

    private static ThreadPoolExecutor newCachedThreadPool(int corePoolSize) {
        if (corePoolSize < 0) {
            return null;
        }

        return new ThreadPoolExecutor(corePoolSize, Integer.MAX_VALUE,
                3L, TimeUnit.SECONDS,
                new SynchronousQueue<Runnable>());
    }

    public static void threadStart(Runnable runnable) {
        getThreadPoolInstance().submit(runnable);
    }

    public static void release() {
        if (mThreadPool != null) {
            mThreadPool.shutdown();
            mThreadPool = null;
        }
    }
}
