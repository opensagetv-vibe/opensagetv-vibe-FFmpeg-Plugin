package org.opensagetv.vibe.ffmpeg;

import java.io.Closeable;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Optional native TS delivery only. Bounded memory/clients/header/write waits;
 * exact owned token/offset, no source paths, encoder launch or control proxy.
 * HTTP and WS consume the same byte owner; neither is a second rendition. */
final class OwnedTsServer implements Closeable {
    private final MimDirectSessionService service;
    private final ServerSocketChannel listener;
    private final Set<SocketChannel> sockets=ConcurrentHashMap.newKeySet();
    private final ThreadPoolExecutor workers=new ThreadPoolExecutor(0,8,30,TimeUnit.SECONDS,
        new SynchronousQueue<Runnable>(),r->{Thread t=new Thread(r,"vibe-owned-ts-delivery");t.setDaemon(true);return t;});
    private volatile boolean closed;
    OwnedTsServer(String address,MimDirectSessionService service)throws IOException {
        this(address,0,service);
    }
    OwnedTsServer(String address,int port,MimDirectSessionService service)throws IOException {
        if(port!=0&&(port<1024||port>65535))throw new IllegalArgumentException("continuous TS port is outside 1024-65535");
        this.service=service;listener=ServerSocketChannel.open();
        try{listener.bind(new InetSocketAddress(InetAddress.getByName(address),port),8);}
        catch(IOException failure){listener.close();throw failure;}
        service.continuousPort(((InetSocketAddress)listener.getLocalAddress()).getPort());
        Thread accept=new Thread(()->{
            while(!closed)try{
                SocketChannel socket=listener.accept();socket.configureBlocking(false);socket.socket().setTcpNoDelay(true);
                sockets.add(socket);
                try{workers.execute(()->handle(socket));}catch(java.util.concurrent.RejectedExecutionException full){sockets.remove(socket);socket.close();}
            }catch(IOException ignored){if(!closed)close();}
        },"vibe-owned-ts-accept");accept.setDaemon(true);accept.start();
    }
    private void handle(SocketChannel socket){
        try(Io io=new Io(socket)){
            String header=io.header();String[] lines=header.split("\r\n");
            String[] request=lines[0].split(" ");
            if(request.length!=3||!"GET".equals(request[0])||!"HTTP/1.1".equals(request[2])){io.reject(405);return;}
            java.util.regex.Matcher path=java.util.regex.Pattern.compile("/v1/direct/(media|tail)/([0-9a-f]{64})/stream\\.ts\\?offset=([0-9]{1,15})").matcher(request[1]);
            if(!path.matches()){io.reject(404);return;}
            String token=path.group(2);long offset=Long.parseLong(path.group(3));
            MimDirectSessionService.Session session=service.get(token);
            if(session==null||!session.continuous||session.continuousBytes==null){io.reject(404);return;}
            Map<String,String> fields=new HashMap<String,String>();
            for(int i=1;i<lines.length;i++){
                int colon=lines[i].indexOf(':');if(colon<=0){io.reject(400);return;}
                String key=lines[i].substring(0,colon).trim().toLowerCase(java.util.Locale.ROOT);
                if(fields.put(key,lines[i].substring(colon+1).trim())!=null){io.reject(400);return;}
            }
            if(fields.containsKey("transfer-encoding")||fields.containsKey("content-length")&&!"0".equals(fields.get("content-length"))){io.reject(400);return;}
            if(fields.containsKey("range")){io.reject(400);return;}
            if("tail".equals(path.group(1))){
                boolean complete=session.continuousBytes.finished()&&session.process!=null&&!session.process.isAlive()&&session.process.exitValue()==0;
                String json="{\"revision\":1,\"epoch\":\""+token+"\",\"bytes\":"+session.continuousBytes.size()+",\"complete\":"+complete+"}";
                io.write(("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nCache-Control: no-store\r\nConnection: close\r\nContent-Length: "+json.length()+"\r\n\r\n"+json).getBytes(StandardCharsets.US_ASCII));return;
            }
            boolean ws="websocket".equalsIgnoreCase(fields.get("upgrade"));
            String wsKey=fields.get("sec-websocket-key");
            if(ws&&(!"13".equals(fields.get("sec-websocket-version"))||wsKey==null||!wsKey.matches("[A-Za-z0-9+/]{22}==")
                ||!java.util.Arrays.asList(fields.getOrDefault("connection","").toLowerCase(java.util.Locale.ROOT).split("\\s*,\\s*")).contains("upgrade"))){io.reject(400);return;}
            final OwnedTsBuffer.Reader reader;
            try{reader=session.continuousBytes.open(offset);}catch(IOException unavailable){io.reject(409);return;}
            try(OwnedTsBuffer.Reader owned=reader){
                if(ws){
                    String accept=Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1").digest((wsKey+"258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.US_ASCII)));
                    io.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: "+accept+"\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                    io.frame(1,("{\"revision\":1,\"epoch\":\""+token+"\",\"offset\":"+offset+"}").getBytes(StandardCharsets.US_ASCII));
                }else io.write(("HTTP/1.1 200 OK\r\nContent-Type: video/mp2t\r\nCache-Control: no-store\r\nConnection: close\r\nX-Vibe-Epoch: "+token+"\r\nX-Vibe-Byte-Start: "+offset+"\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                byte[] data=new byte[32768];int n;
                while(!closed&&(n=owned.read(data,0,data.length))!=-1){
                    if(ws)io.frame(2,data,n);else io.write(data,0,n);
                }
                if(ws)io.frame(8,new byte[]{3,(byte)232}); // normal1000, never inferred by the client from TCP EOF
            }
        }catch(Exception unavailable){/* Exact-offset HTTP takeover may recover this owner's bytes. */}
        finally{sockets.remove(socket);try{socket.close();}catch(IOException ignored){}}
    }
    public void close(){
        closed=true;service.continuousPort(0);try{listener.close();}catch(IOException ignored){}
        for(SocketChannel socket:sockets)try{socket.close();}catch(IOException ignored){}
        workers.shutdownNow();
    }
    private static final class Io implements Closeable {
        final SocketChannel socket;final Selector selector;
        Io(SocketChannel socket)throws IOException{this.socket=socket;selector=Selector.open();socket.register(selector,0);}
        void waitFor(int operation,long deadline)throws IOException{
            long remaining=deadline-System.nanoTime();if(remaining<=0)throw new IOException("ts_socket_timeout");
            socket.keyFor(selector).interestOps(operation);selector.select(Math.max(1,TimeUnit.NANOSECONDS.toMillis(remaining)));selector.selectedKeys().clear();
        }
        String header()throws IOException{
            ByteBuffer one=ByteBuffer.allocate(1);StringBuilder text=new StringBuilder();long deadline=System.nanoTime()+5_000_000_000L;
            while(text.length()<8192){
                if(System.nanoTime()>=deadline)throw new IOException("ts_header_timeout");
                one.clear();int n=socket.read(one);if(n<0)throw new IOException("ts_header_eof");if(n==0){waitFor(SelectionKey.OP_READ,deadline);continue;}
                int value=one.array()[0]&255;if(value!=9&&value!=10&&value!=13&&(value<32||value>126))throw new IOException("ts_bad_header");
                text.append((char)value);if(text.length()>=4&&text.substring(text.length()-4).equals("\r\n\r\n"))return text.substring(0,text.length()-4);
            }throw new IOException("ts_header_limit");
        }
        void write(byte[] bytes)throws IOException{write(bytes,0,bytes.length);}
        void write(byte[] bytes,int offset,int length)throws IOException{
            ByteBuffer buffer=ByteBuffer.wrap(bytes,offset,length);long deadline=System.nanoTime()+15_000_000_000L;
            while(buffer.hasRemaining()){
                if(System.nanoTime()>=deadline)throw new IOException("ts_write_timeout");
                if(socket.write(buffer)==0)waitFor(SelectionKey.OP_WRITE,deadline);
            }
        }
        void frame(int opcode,byte[] bytes)throws IOException{frame(opcode,bytes,bytes.length);}
        void frame(int opcode,byte[] bytes,int length)throws IOException{
            if(length<126)write(new byte[]{(byte)(128|opcode),(byte)length});
            else write(new byte[]{(byte)(128|opcode),126,(byte)(length>>8),(byte)length});
            write(bytes,0,length);
        }
        void reject(int status)throws IOException{write(("HTTP/1.1 "+status+" Unavailable\r\nContent-Length: 0\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));}
        public void close()throws IOException{try{socket.close();}finally{selector.close();}}
    }
}
