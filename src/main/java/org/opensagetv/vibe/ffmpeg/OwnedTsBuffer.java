package org.opensagetv.vibe.ffmpeg;

import java.io.IOException;

/** One producer, bounded retained bytes, one replaceable read lease. Delivery
 * never starts another encoder or guesses a timestamp/byte offset. */
final class OwnedTsBuffer {
    private final byte[] bytes;
    private long end, credit, lease;
    private boolean finished, closed, failed;
    OwnedTsBuffer(int capacity) {
        if(capacity<188||capacity>8*1024*1024)throw new IllegalArgumentException("invalid_ts_capacity");
        bytes=new byte[capacity];
    }
    synchronized long size(){return end;}
    synchronized boolean finished(){return finished&&!closed&&!failed;}
    synchronized long floor(){return Math.max(0,end-bytes.length);}
    synchronized void append(byte[] source,int offset,int length)throws IOException {
        if(source==null||offset<0||length<0||offset>source.length-length)throw new IndexOutOfBoundsException();
        while(length>0){
            while(!closed&&!finished&&end-credit>=bytes.length)await();
            if(closed||finished)throw new IOException("ts_producer_retired");
            int index=(int)(end%bytes.length);
            int n=(int)Math.min(Math.min(length,bytes.length-index),bytes.length-(end-credit));
            System.arraycopy(source,offset,bytes,index,n);end+=n;offset+=n;length-=n;notifyAll();
        }
    }
    synchronized Reader open(long position)throws IOException {
        if(closed||position<floor()||position>end||position>credit)throw new IOException("ts_offset_unavailable");
        Reader reader=new Reader(++lease,position);notifyAll();return reader;
    }
    synchronized void finish(){finished=true;notifyAll();}
    synchronized void fail(){failed=finished=true;notifyAll();}
    synchronized void close(){closed=finished=true;lease++;notifyAll();}
    private void await()throws IOException {
        try{wait(1000);}catch(InterruptedException e){Thread.currentThread().interrupt();throw new IOException("ts_interrupted",e);}
    }
    final class Reader implements java.io.Closeable {
        private final long identity;private long position;private boolean released;
        Reader(long identity,long position){this.identity=identity;this.position=position;}
        int read(byte[] target,int offset,int length)throws IOException {
            if(target==null||offset<0||length<0||offset>target.length-length)throw new IndexOutOfBoundsException();
            if(length==0)return 0;
            synchronized(OwnedTsBuffer.this){
                long began=System.nanoTime();
                while(true){
                    if(closed||released||identity!=lease)throw new IOException("ts_reader_retired");
                    if(position<floor())throw new IOException("ts_offset_unavailable");
                    if(position<end)break;
                    if(finished){if(failed)throw new IOException("ts_producer_failed");return -1;}
                    if(System.nanoTime()-began>20_000_000_000L)throw new IOException("ts_read_timeout");
                    await();
                }
                int index=(int)(position%bytes.length);
                int n=(int)Math.min(Math.min(length,bytes.length-index),end-position);
                System.arraycopy(bytes,index,target,offset,n);position+=n;
                credit=Math.max(credit,position);OwnedTsBuffer.this.notifyAll();return n;
            }
        }
        public void close(){synchronized(OwnedTsBuffer.this){released=true;OwnedTsBuffer.this.notifyAll();}}
    }
}
