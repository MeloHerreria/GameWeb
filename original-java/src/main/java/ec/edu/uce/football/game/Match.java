package ec.edu.uce.football.game;
import java.util.*;
/** Modelo del encuentro: posiciones, posesión, física y marcador. */
public class Match {
 public static final int WIDTH=960, HEIGHT=540;
 /** Jugador con posición, dirección y dorsal. */
 public static class Player {
 public double x,y,dx=1,dy; public final int side,number; public int goals;
 public Player(int side,int number,double x,double y){this.side=side;this.number=number;this.x=x;this.y=y;dx=side==0?1:-1;}
 public void move(double a,double b,double speed){double d=Math.hypot(a,b);if(d>0){dx=a/d;dy=b/d;x=Math.clamp(x+dx*speed,18,WIDTH-18);y=Math.clamp(y+dy*speed,18,HEIGHT-18);}}
 }
 /** Balón libre con fricción. */
 public static class Ball {public double x=480,y=270,vx,vy; public void move(){x+=vx;y+=vy;vx*=.985;vy*=.985;}}
 public final Player[][] teams=new Player[2][5]; public final Ball ball=new Ball(); public final int[] score=new int[2], selected={1,1}; public Player owner,lastTouch; public int cooldown,celebration; public boolean paused; public double remaining; public final boolean solo; public final int difficulty;
 public Match(boolean solo,int seconds,int difficulty){this.solo=solo;remaining=seconds;this.difficulty=difficulty;for(int s=0;s<2;s++)for(int i=0;i<5;i++)teams[s][i]=new Player(s,i+1,0,0);reset();}
 /** Reubica los equipos después de un gol. */
 public void reset(){int[] xs={40,240,240,390,390},ys={270,130,410,190,350};for(int s=0;s<2;s++)for(int i=0;i<5;i++){Player p=teams[s][i];p.x=s==0?xs[i]:WIDTH-xs[i];p.y=ys[i];}ball.x=480;ball.y=270;ball.vx=ball.vy=0;owner=null;lastTouch=null;cooldown=20;}
 public Player nearest(int side){return ec.edu.uce.football.algorithms.Algorithms.nearest(teams[side],ball.x,ball.y);}
 public void change(int side){selected[side]=(selected[side]+1)%5;}
 public void kick(int side,boolean pass){Player p=teams[side][selected[side]];if(owner!=p)return;release(p,pass);}
 private void release(Player p,boolean pass){double tx=p.side==0?WIDTH+20:-20,ty=270;if(pass){Player best=null;double distance=Double.MAX_VALUE;for(Player q:teams[p.side])if(q!=p){double d=Math.hypot(q.x-p.x,q.y-p.y);if(d<distance){best=q;distance=d;}}tx=best.x;ty=best.y;}double a=tx-p.x,b=ty-p.y,d=Math.max(1,Math.hypot(a,b));ball.x=p.x;ball.y=p.y;ball.vx=a/d*(pass?8:13);ball.vy=b/d*(pass?8:13);owner=null;lastTouch=p;cooldown=12;}
 /** Actualiza un paso de simulación de 16 ms. */
 public void tick(double[] directions){if(paused||remaining<=0)return;if(celebration>0){celebration--;return;}remaining=Math.max(0,remaining-.016);if(cooldown>0)cooldown--;for(int s=0;s<2;s++){Player chase=nearest(s);for(int i=0;i<5;i++){Player p=teams[s][i];if(!(solo&&s==1)&&i==selected[s])p.move(directions[s*2],directions[s*2+1],3.6);else if(i==0)p.move((s==0?38:922)-p.x,Math.clamp(ball.y,205,335)-p.y,Math.min(2.5,Math.hypot((s==0?38:922)-p.x,Math.clamp(ball.y,205,335)-p.y)));else if(p==owner)p.move(s==0?1:-1,(270-p.y)*.008,2.5);else if(p==chase)p.move(ball.x-p.x,ball.y-p.y,solo&&s==1?1.9+difficulty*.45:2.1);else {double tx=(s==0?1:-1)*(i<3?240:390)+(s==0?0:960)+(ball.x-480)*.25,ty=i%2==0?390:150;double d=Math.hypot(tx-p.x,ty-p.y);p.move(tx-p.x,ty-p.y,Math.min(1.5,d));}}}
 for(Player[] group:teams)for(Player p:group)for(Player[] other:teams)for(Player q:other)if(p!=q){double a=p.x-q.x,b=p.y-q.y,d=Math.hypot(a,b);if(d>0&&d<27)p.move(a,b,(27-d)*.15);}
 if(owner!=null){ball.x=owner.x+owner.dx*17;ball.y=owner.y+owner.dy*17;if(cooldown==0){for(Player p:teams[1-owner.side])if(Math.hypot(p.x-ball.x,p.y-ball.y)<18){owner=p;lastTouch=p;cooldown=25;break;}}if(owner!=null&&solo&&owner.side==1&&cooldown==0){if(owner.x<300)release(owner,false);else if(Math.random()<.018)release(owner,true);}}
 else {ball.move();if(cooldown==0)for(Player[] group:teams)for(Player p:group)if(owner==null&&Math.hypot(p.x-ball.x,p.y-ball.y)<19){owner=p;lastTouch=p;cooldown=22;ball.vx=ball.vy=0;}}
 checkGoal();if(ball.y<8||ball.y>532){ball.y=Math.clamp(ball.y,8,532);ball.vy*=-.8;}if((ball.y<=210||ball.y>=330)&&(ball.x<8||ball.x>952)){ball.x=Math.clamp(ball.x,8,952);ball.vx*=-.8;}}
 public boolean checkGoal(){if(ball.y>210&&ball.y<330&&(ball.x<=0||ball.x>=960)){int s=ball.x>=960?0:1;score[s]++;if(lastTouch!=null&&lastTouch.side==s)lastTouch.goals++;reset();celebration=95;return true;}return false;}
}
