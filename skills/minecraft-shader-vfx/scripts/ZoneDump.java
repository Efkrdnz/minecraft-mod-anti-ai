import com.example.examplemod.vfx.*;
import java.io.*; import java.util.*;
public class ZoneDump {
  static StringBuilder sb=new StringBuilder();
  public static void main(String[] a) throws Exception {
    BufferedReader in=new BufferedReader(new InputStreamReader(System.in)); String l;
    while((l=in.readLine())!=null){ String[] p=l.trim().split("\\s+"); if(p.length<2)continue;
      sb.append("MESH ").append(p[0]).append('\n'); float[] f=new float[p.length];
      for(int i=2;i<p.length;i++) f[i]=p[i].equals("nan")?Float.NaN:p[i].contains("=")?0:Float.parseFloat(p[i]);
      ZoneMeshes.Sink s=(x,y,z,u,v,r,g,b,k)->sb.append(x+" "+y+" "+z+" "+u+" "+v+" "+r+" "+g+" "+b+" "+k+"\n");
      ZoneMeshes.Ground gr=(bx,bz)->{ return 0f; };
      // name "sheet:FILE:COL" or "lid:RADIUS:MAX" / "side:RADIUS:MAX": the same mesh through the fallback writer
      String[] q=p[0].split(":");
      if(q.length==3){ ZoneSheets.Out o=(x,y,z,u,v)->sb.append(x+" "+y+" "+z+" "+u+" "+v+" 255 255 255 255\n");
        s=q[0].equals("rim")?ZoneSheets.rim(o,q[1],Integer.parseInt(q[2]),(int)f[7]):q[0].equals("sheet")?ZoneSheets.cells(o,q[1],Integer.parseInt(q[2])):ZoneSheets.shell(o,Float.parseFloat(q[1]),q[0].equals("lid"),Integer.parseInt(q[2])); }
      if(p[p.length-1].startsWith("spread=")) gr=ZoneSheets.spreading(null,f[2],Integer.parseInt(p[p.length-1].substring(7)),(int)f[7]);
      switch(p[1]){
        case "plates": ZoneMeshes.plates(s,(int)f[2],f[3],(int)f[4],(int)f[5],(int)f[6],(int)f[7],f[8]);break;
        case "shell": { int sd=(int)f[2], ev=(int)f[8]; boolean fall=f[12]==1;
          ZoneMeshes.shell(s,sd,f[3],(int)f[4],f[5],f[6],(int)f[7],fall?ZoneMeshes.collapse(sd,ev):ZoneMeshes.dent(f[9],f[10],f[11],ev,f[3]),fall);break; }
        case "aura": ZoneMeshes.aura(s,(int)f[2],f[3],f[4],f[5]);break;
        case "curtain": ZoneMeshes.curtain(s,(int)f[2],f[3],f[4],(int)f[5],(int)f[6]);break;
        case "wall": ZoneMeshes.wall(s,(int)f[2],f[3],f[4],(int)f[5],gr);break;
        case "blocks": ZoneMeshes.wallOnBlocks(s,(int)f[2],(int)f[3],(int)f[4],f[5],(int)f[6],gr);break;
        case "ground": ZoneMeshes.ground(s,f[2],f[3],f[4],f[5],(int)f[6],(int)f[7],(int)f[8],(int)f[9],gr);break;
        case "facing": ZoneMeshes.facing(s,f[2],f[3],new float[]{f[4],f[5],f[6]},new float[]{f[7],f[8],f[9]},(int)f[10],(int)f[11],(int)f[12],(int)f[13]);break;
      } }
    System.out.print(sb);
  }
}
