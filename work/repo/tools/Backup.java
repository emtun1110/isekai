import java.nio.file.*;
import java.nio.channels.*;
import java.util.*;
import java.util.zip.*;
import java.io.*;
import java.time.*;
import java.time.format.*;

public class Backup {
    static boolean vpn(String ip){
        if(!ip.matches("100[.][0-9]{2,3}[.][0-9]{1,3}[.][0-9]{1,3}"))return false;
        try{
            var addr=java.net.InetAddress.getByName(ip);
            int second=addr.getAddress()[1]&255;
            return addr.getHostAddress().equals(ip)&&second>=64&&second<=127;
        }catch(Exception e){return false;}
    }
    public static void main(String[] args) throws Exception {
        Properties cfg=new Properties();
        try(var in=Files.newInputStream(Path.of("server.properties"))){cfg.load(in);}
        if(args.length>0 && args[0].equals("--local") &&
            (!"127.0.0.1".equals(cfg.getProperty("server-ip")) ||
             !"false".equals(cfg.getProperty("online-mode")) ||
             !"false".equals(cfg.getProperty("enable-rcon"))))
            throw new IOException("Local profile requires loopback, offline mode and RCON off");
        if(args.length>0 && args[0].equals("--team")){
            String ip=cfg.getProperty("server-ip","");
            if(!vpn(ip)||!"false".equals(cfg.getProperty("online-mode"))||!"false".equals(cfg.getProperty("enable-rcon")))
                throw new IOException("Set server-ip to the host Tailscale IPv4 and keep RCON off");
            Properties users=new Properties();
            Set<String> names=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            Set<String> hosts=new HashSet<>();
            for(String line:Files.readAllLines(Path.of("friends.properties"))){
                if(line.isBlank()||line.startsWith("#"))continue;
                String[] a=line.split("=",-1);
                if(a.length!=2||!a[0].matches("[A-Za-z0-9_]{1,16}")||!vpn(a[1])||!names.add(a[0])||!hosts.add(a[1]))
                    throw new IOException("Check friends.properties: one unique Name=IP per device");
                users.setProperty(a[0],a[1]);
            }
            if(!users.containsValue(ip))throw new IOException("Add host player to friends.properties");
        }
        String name=cfg.getProperty("level-name","world");
        Path world=Path.of(name);
        if(world.isAbsolute() || world.getNameCount()!=1 || name.equals(".") || name.equals("..") || name.isBlank() || Files.isSymbolicLink(world))
            throw new IOException("Unsafe world name");
        if(Files.notExists(world)){System.out.println("New world, skipping backup");return;}
        if(!Files.isRegularFile(world.resolve("level.dat"))) throw new IOException("Missing level.dat");
        Path lock=world.resolve("session.lock");
        if(Files.isSymbolicLink(lock)) throw new IOException("Invalid lock");
        try(var channel=FileChannel.open(lock,StandardOpenOption.CREATE,StandardOpenOption.WRITE);
            var held=channel.tryLock()){
            if(held==null) throw new IOException("Stop Minecraft before backup");
            Path dir=Files.createDirectories(Path.of("../ISEKAI-backups"));
            Path tmp=Files.createTempFile(dir,"world-",".partial");
            try{
                try(var out=new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)))){
                    out.setLevel(1);
                    for(Path root:List.of(world,Path.of("config"),Path.of("giftcode.txt"),Path.of("server.properties"),Path.of("SHA256.txt"),Path.of("friends.properties"),Path.of("whitelist.json"),Path.of("ops.json"),Path.of("banned-players.json"),Path.of("banned-ips.json"))){
                        if(Files.notExists(root))continue;
                        try(var walk=Files.walk(root)){
                            var it=walk.iterator();
                            while(it.hasNext()){
                                Path file=it.next();
                                if(Files.isSymbolicLink(file))throw new IOException("Link: "+file);
                                if(Files.isDirectory(file)||file.equals(lock))continue;
                                if(!Files.isRegularFile(file))throw new IOException("Invalid file "+file);
                                out.putNextEntry(new ZipEntry(file.toString().replace(File.separatorChar,'/')));
                                Files.copy(file,out);
                                out.closeEntry();
                            }
                        }
                    }
                }
                try(var z=new ZipFile(tmp.toFile())){
                    if(z.getEntry(name+"/level.dat")==null)throw new IOException("No level.dat");
                    var entries=z.entries();
                    while(entries.hasMoreElements()){
                        var e=entries.nextElement();
                        var crc=new CRC32();
                        try(var in=new CheckedInputStream(z.getInputStream(e),crc)){
                            if(in.transferTo(OutputStream.nullOutputStream())!=e.getSize()||crc.getValue()!=e.getCrc())throw new IOException(e.getName());
                        }
                    }
                }
                var dest=dir.resolve("world-"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"))+".zip");
                Files.move(tmp,dest);
                System.out.println("Backup OK: "+dest);
            }finally{Files.deleteIfExists(tmp);}
        }
    }
}
