package ec.edu.uce.football.algorithms;
import ec.edu.uce.football.game.Match.Player;
import java.util.function.Consumer;
/** Algoritmos explícitos con contadores de comparaciones y escrituras. */
public class Algorithms {
 public static Player nearest(Player[] players,double x,double y){Player best=null;double min=Double.MAX_VALUE;for(Player p:players){double d=Math.hypot(p.x-x,p.y-y);if(d<min){min=d;best=p;}}return best;}
 public static int binary(int[] a,int key,Consumer<String> log){int l=0,r=a.length-1;while(l<=r){int m=(l+r)/2;log.accept("Intervalo "+l+"–"+r+", centro "+m+": "+a[m]);if(a[m]==key)return m;if(a[m]<key)l=m+1;else r=m-1;}return -1;}
 public record Metrics(long comparisons,long moves,long nanos){}
 public static Metrics sort(int[] a,int type,Consumer<String> log){long c=0,w=0,start=System.nanoTime();int n=a.length;switch(type){case 0:for(int i=n-1;i>0;i--){boolean changed=false;for(int j=0;j<i;j++){c++;if(a[j]>a[j+1]){int t=a[j];a[j]=a[j+1];a[j+1]=t;w+=2;changed=true;}}if(!changed)break;}break;case 1:for(int i=0;i<n-1;i++){int m=i;for(int j=i+1;j<n;j++){c++;if(a[j]<a[m])m=j;}if(m!=i){int t=a[i];a[i]=a[m];a[m]=t;w+=2;}}break;default:for(int gap=type==2?1:n/2;gap>0;gap=type==2?0:gap/2){if(log!=null)log.accept("Intervalo: "+gap);for(int i=gap;i<n;i++){int v=a[i],j=i;while(j>=gap){c++;if(a[j-gap]<=v)break;a[j]=a[j-gap];w++;j-=gap;}a[j]=v;w++;if(log!=null)log.accept(java.util.Arrays.toString(a));}}}return new Metrics(c,w,System.nanoTime()-start);}
 public static int sum(int[] a){int total=0;for(int v:a)total+=v;return total;}
 public static int recursive(int[] a,int n,Consumer<String> log){log.accept("Llamada con n = "+n);return n==0?0:a[n-1]+recursive(a,n-1,log);}
}
