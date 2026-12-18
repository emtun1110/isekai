import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
import java.io.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Pack {
    static String ver="1.1.2-beta.2";
    static String hash(byte[] data,String alg)throws Exception{
        return HexFormat.of().formatHex(MessageDigest.getInstance(alg).digest(data));
    }
    static byte[] read(String file,String sha)throws Exception{
        var data=Files.readAllBytes(Path.of(file));
        if(!hash(data,"SHA-256").equals(sha))throw new IOException("Wrong file: "+file);
        return data;
    }
    static void put(ZipOutputStream z,String name,byte[] data)throws Exception{
        var entry=new ZipEntry(name); entry.setTimeLocal(java.time.LocalDateTime.of(2001,1,1,0,0)); z.putNextEntry(entry);
        z.write(data);
        z.closeEntry();
    }
    public static void main(String[] args)throws Exception{
        boolean team=args.length==1 && args[0].equals("--team");
        boolean local=args.length==1 && args[0].equals("--local");
        byte[] base=read("Isekai-1.1.2-beta.1.jar","415d92d72e0d5a05f42c553568ba6942091e6056ae5db3b70adc2aa97ff9e7c9");
        var buf=new ByteArrayOutputStream();
        try(var in=new ZipInputStream(new ByteArrayInputStream(base)); var out=new ZipOutputStream(buf)){
            ZipEntry e;
            while((e=in.getNextEntry())!=null){
                var bytes=in.readAllBytes();
                if(e.getName().equals("META-INF/mods.toml")) bytes=new String(bytes,UTF_8).replace("1.1.2-beta.1",ver).getBytes(UTF_8);
                put(out,e.getName(),bytes);
            }
            put(out,"vn/isekai/Friends.class",Pack.class.getResourceAsStream("/vn/isekai/Friends.class").readAllBytes());
        }
        byte[] mod=buf.toByteArray();
        byte[] backup=Pack.class.getResourceAsStream("/Backup.class").readAllBytes();
        Path dir=Files.createTempDirectory(Path.of("."),(team?"TEAM-":local?"LOCAL-":"")+"ISEKAI-"+ver+"-");
        for(boolean server:new boolean[]{true,false}){
            String file=server?"ISEKAI-1.1.1-Server-Clean.zip":"ISEKAI-1.1.1-Client.mrpack";
            String sha=server?"b10d18de6ff8723656d98ea36fb6c884c86c880e84cce57af3ea5adb937d0d2c":"b183ca4f31a9d5aba86a0a9ffb9bba42ea54bbbeeab04058db0be363f1077383";
            Path output=dir.resolve(file.replace("1.1.1",ver));
            try(var in=new ZipInputStream(new ByteArrayInputStream(read(file,sha)));
                var out=new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(output)))){
                out.setLevel(1);
                ZipEntry entry;
                while((entry=in.getNextEntry())!=null){
                    String name=entry.getName();
                    byte[] bytes=in.readAllBytes();
                    if(name.endsWith("/mods/Isekai-1.1.1.jar")){
                        bytes=mod;
                        name=name.replace("1.1.1",ver);
                    }else if(name.equals("overrides/00-MRPACK.txt")){
                        bytes=("ISEKAI "+ver+" • Nhập vào hồ sơ Prism mới. Sổ tay 1.1.1 là tài liệu nền. Sao lưu thế giới trước khi thử.").getBytes(UTF_8);
                    }else if(Set.of("CHAY-SERVER.bat","Server/server.properties","Server/HUONG-DAN.txt","modrinth.index.json").contains(name)){
                        String s=new String(bytes,UTF_8).replace("1.1.1",ver);
                        if((local||team) && name.endsWith("server.properties")){
                            s=s.replace("online-mode=true","online-mode=false").replace("enforce-secure-profile=true","enforce-secure-profile=false")+"\r\nserver-ip=127.0.0.1\r\n";
                        }
                        if(team && name.endsWith("HUONG-DAN.txt"))s=s.substring(0,s.indexOf("Máy chủ vào"))+"Dùng Tailscale. Xem CHOI-NHOM.md. Không công khai cổng.\r\n";
                        if(team && name.endsWith("server.properties"))s=s.replace("view-distance=8","view-distance=6").replace("simulation-distance=6","simulation-distance=4");
                        if(local && name.endsWith("HUONG-DAN.txt")){
                            s=s.substring(0,s.indexOf("Máy chủ vào"))+"Chỉ chơi trên máy này qua 127.0.0.1. Không mở cổng hay dùng đường hầm. Giữ nguyên tên nhân vật kể cả chữ hoa, chữ thường.\r\n";
                        }
                        if(name.endsWith(".bat"))s=s.replace(":launch\r\n",":launch\r\n\"%JAVA%\" -cp backup Backup\r\nif errorlevel 1 goto fail\r\n");
                        if(team && name.endsWith(".bat"))s=s.replace("-cp backup Backup","-cp backup Backup --team").replace("@user_jvm_args.txt","@user_jvm_args.txt -Disekai.team=true");
                        if(local && name.endsWith(".bat"))s=s.replace("-cp backup Backup","-cp backup Backup --local");
                        bytes=s.getBytes(UTF_8);
                    }else if(name.endsWith("SHA256.txt")||name.endsWith("DANH-SACH-MOD.tsv")){
                        String s=new String(bytes,UTF_8);
                        for(String line:s.split("\\r?\\n"))if(line.contains("mods/Isekai-1.1.1.jar")){
                            String row=server?hash(mod,"SHA-256")+"  mods/Isekai-"+ver+".jar":
                              "mods/Isekai-"+ver+".jar\t"+mod.length+"\t"+hash(mod,"SHA-512")+"\tISEKAI "+ver+" / Mây Đào";
                            s=s.replace(line,row);
                        }
                        if(server)s+= (s.endsWith("\n")?"":"\r\n")+hash(backup,"SHA-256")+"  backup/Backup.class\r\n";
                        bytes=s.getBytes(UTF_8);
                    }
                    put(out,name,bytes);
                }
                if(server && team)put(out,"Server/friends.properties","# First set server-ip in server.properties to your Tailscale IPv4. Add one line per player.\r\n# PlayerName=100.88.10.11\r\n".getBytes(UTF_8));
                if(server)put(out,"Server/backup/Backup.class",backup);
            }
            try(var in=new ZipInputStream(Files.newInputStream(output))){
                while(in.getNextEntry()!=null)in.transferTo(OutputStream.nullOutputStream());
            }
            System.out.println("OK "+output);
        }
    }
}
