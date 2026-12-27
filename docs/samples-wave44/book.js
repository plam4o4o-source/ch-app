// „Жива книга“ — чиста геометрия (точки → проекция → плоскости), за да се пренесе 1:1 в Compose Canvas.
const TH={
 bordo:{bg:'#FBF7F0',cover:[122,33,46],spine:[84,20,30],gold:'#D9B45E',end:[239,226,198],page:[255,252,244],ink:'#B9A98C',edge:'#CDBB97',rib:'#A3283A',ok:'#1F6A44',sh:'rgba(60,30,20,'},
 zeleno:{bg:'#FBF7F0',cover:[30,74,54],spine:[18,50,36],gold:'#D9B45E',end:[239,226,198],page:[255,252,244],ink:'#B9A98C',edge:'#CDBB97',rib:'#A3283A',ok:'#1F6A44',sh:'rgba(30,40,25,'},
 tamna:{bg:'#17110D',cover:[126,36,50],spine:[84,20,30],gold:'#E3C06C',end:[214,199,168],page:[240,231,212],ink:'#A8977A',edge:'#B5A27E',rib:'#C24A5C',ok:'#1F6A44',sh:'rgba(0,0,0,'},
 noshtna:{bg:'#0A0E1E',cover:[72,48,140],spine:[46,30,98],gold:'#E8C878',end:[205,205,226],page:[236,236,248],ink:'#9C9CBC',edge:'#A9A9C8',rib:'#8F6BF0',ok:'#1F7A5C',sh:'rgba(0,0,0,'}};
const W=1,H=1.36,T=.15,CT=.022,OV=.035,N=18,D2=Math.PI/180;
const cl=(v,a=0,b=1)=>Math.min(b,Math.max(a,v)), seg=(t,a,b)=>cl((t-a)/(b-a));
const io=t=>t<.5?4*t*t*t:1-Math.pow(-2*t+2,3)/2, out=t=>1-Math.pow(1-t,3), sm=t=>t*t*(3-2*t);
const rgb=(c,k,a=1)=>`rgba(${c.map(v=>Math.round(cl(v*k,0,255))).join(',')},${a})`;
class Book{
 constructor(ctx,w,h,th){this.c=ctx;this.w=w;this.h=h;this.t=TH[th];}
 // x — от гръбчето надясно, y — по височината на страницата, z — към читателя
 P(x,y,z){const f=this.tilt,Y=(y-H/2),X=x-this.cx,cy=Y*Math.cos(f)-0*z, Yy=Y*Math.cos(f)+z*Math.sin(f), Z=-Y*Math.sin(f)+z*Math.cos(f), k=7.2/(7.2-Z);
  return [this.w/2+X*k*this.u,this.h*.595-Yy*k*this.u];}
 path(pts,close=true){const c=this.c;c.beginPath();pts.forEach((p,i)=>i?c.lineTo(...p):c.moveTo(...p));if(close)c.closePath();}
 fill(pts,s){this.path(pts);this.c.fillStyle=s;this.c.fill();}
 line(pts,s,w,cap='round'){this.path(pts,false);const c=this.c;c.strokeStyle=s;c.lineWidth=w*this.u/250;c.lineCap=cap;c.lineJoin='round';c.stroke();}
 // корица: правоъгълник със заоблен външен ръб, завъртян на ъгъл a около гръбчето; f(s,y) → 3D
 cov(a,z0,off=0){const ca=Math.cos(a),sa=Math.sin(a);return(s,y)=>this.P(s*ca-off*sa,y,z0+s*sa+off*ca);}
 plate(m,s0,s1,y0,y1,r){const p=[m(s0,y0)];for(let i=0;i<=6;i++){const q=i/6*Math.PI/2;p.push(m(s1-r+r*Math.sin(q),y0+r-r*Math.cos(q)));}for(let i=0;i<=6;i++){const q=i/6*Math.PI/2;p.push(m(s1-r+r*Math.cos(q),y1-r+r*Math.sin(q)));}p.push(m(s0,y1));return p;}
 cover(a,z0,front){const t=this.t,s1=W+OV,y0=-OV,y1=H+OV,r=.05,deg=a/D2,c=this.c;
  const outer=this.cov(a,z0,CT),inner=this.cov(a,z0,0);
  const showOut=deg<90-this.vis;               // лицето на корицата към нас
  const A=this.plate(showOut?inner:outer,0,s1,y0,y1,r),B=this.plate(showOut?outer:inner,0,s1,y0,y1,r);
  this.fill(A,rgb(t.spine,.85));
  for(let i=0;i<A.length-1;i++)this.fill([A[i],A[i+1],B[i+1],B[i]],rgb(t.spine,.95+.25*(i<4)));
  const light=.82+.26*Math.cos(a-.35);
  if(showOut){c.save();this.path(B);c.clip();const M=16;for(let i=0;i<M;i++){const q=i/M*s1,q2=(i+1)/M*s1+.006,e=q/s1;const f=e<.06?.78:e<.12?.7+.35*(e-.06)/.06:1.06-.2*e;this.fill([outer(q,y0),outer(q2,y0),outer(q2,y1),outer(q,y1)],rgb(t.cover,light*f));}
   c.globalAlpha*=.05;for(let i=0;i<46;i++)this.line([outer(0,i/45*H),outer(s1,i/45*H)],'#fff',.7);c.restore();
   this.gild(outer,.92*light+.08);
  }else if(front!==0){const k=.86+.16*Math.abs(Math.cos(a));this.fill(B,rgb(t.end,k));
   const q=(m,i)=>[m(i,i),m(s1-i-OV,i),m(s1-i-OV,H-i),m(i,H-i),m(i,i)];this.line(q(inner,.07),t.gold,1.6);}
 }
 gild(m,a){const g=this.t.gold,c=this.c;c.save();c.globalAlpha=a;const R=(x0,y0,x1,y1,w)=>this.line([m(x0,y0),m(x1,y0),m(x1,y1),m(x0,y1),m(x0,y0)],g,w);
  R(.17,.09,.95,H-.09,2.2);R(.205,.125,.915,H-.125,1);
  const X=.56,Y=H/2+.05,di=(x,y,r,f,w=1.6)=>{const p=[m(x,y+r),m(x+r,y),m(x,y-r),m(x-r,y)];f?this.fill(p,g):this.line([...p,p[0]],g,w)};
  di(X,Y,.235,0,2.2);di(X,Y,.17,0,1.3);di(X,Y,.075,1);for(const[i,j]of[[1,0],[-1,0],[0,1],[0,-1]])di(X+i*.125,Y+j*.125,.026,1);
  for(const[i,j]of[[1,1],[-1,1],[1,-1],[-1,-1]]){di(X+i*.2,Y+j*.2,.04,1);di(X+i*.265,Y+j*.265,.018,1);}
  for(const yy of[.235,H-.235])for(let i=0;i<9;i++)di(.29+i*.0675,yy,i%2?.013:.026,1);
  c.restore();}
 top(x,o,th,dir){const e=1-Math.exp(-Math.abs(x)/.085);return th*((1-o)+o*(e*(1.12-.12*Math.abs(x)/W)));}
 stack(dir,th,o,z0){if(th<.004)return;const t=this.t,n=N,ed=[],bt=[];const m=(s,y)=>this.P(dir*s,y,z0+this.top(s,o,th));
  for(let i=0;i<=n;i++){const s=i/n*W;ed.push(m(s,0));bt.unshift(this.P(dir*s,0,z0));}
  this.fill([this.P(dir*W,0,z0),this.P(dir*W,H,z0),m(W,H),m(W,0)],rgb(t.page,.8));           // външният ръб
  this.fill([...ed,...bt],rgb(t.page,.86));                                                  // предният ръб с листовете
  const L=Math.max(2,Math.round(th/T*9));for(let k=1;k<L;k++){const p=[];for(let i=0;i<=n;i++){const s=i/n*W;p.push(this.P(dir*s,0,z0+this.top(s,o,th)*k/L));}this.line(p,t.edge,.9,'butt');}
  this.surf(m,dir,1);return m;}
 surf(m,dir,k,al=1){const t=this.t;for(let i=0;i<N;i++){const a=i/N*W,b=(i+1)/N*W+.004,q=.905+.095*(1-Math.exp(-a/.12));this.fill([m(a,0),m(Math.min(b,W),0),m(Math.min(b,W),H),m(a,H)],rgb(t.page,k*q));}
  this.line([m(0,0),...Array.from({length:N},(_,i)=>m((i+1)/N*W,0))],t.edge,.8);}
 text(m,seed,al=1,upto=9,left=false){const c=this.c,t=this.t;c.save();c.globalAlpha=al;const s0=.16,s1=.88;let k=0;
  for(let i=0;i<upto;i++){const y=H-.24-i*.105;if(y<.2)break;const e=i%4==3?.55:.94+.06*Math.sin(seed+i*2.1);const p=[];for(let j=0;j<=8;j++)p.push(m(left?1.04-(s0+(s1-s0)*e*j/8):s0+(s1-s0)*e*j/8,y));this.line(p,t.ink,2.1);}c.restore();}
 curl(p,b){ // лист при напредък p (0 — вдясно, 1 — вляво); коренът води, краят изостава
  const th=p*Math.PI,k=b*Math.sin(Math.PI*p),xs=[0],zs=[0];for(let i=0;i<N;i++){const s=(i+.5)/N,al=cl(th+k*(1-1.9*s),0,Math.PI);xs.push(xs[i]+Math.cos(al)*W/N);zs.push(zs[i]+Math.sin(al)*W/N);}
  const z0=this.z+.02;return(s,y)=>{const f=cl(s/W)*N,i=Math.min(N-1,Math.floor(f)),q=f-i,x=xs[i]+(xs[i+1]-xs[i])*q,z=zs[i]+(zs[i+1]-zs[i])*q;return this.P(x,y,z0+Math.max(z,this.top(Math.abs(x),1,x>0?this.tr:this.tl)*1.02));};}
 leaf(p){const m=this.curl(p,.95),t=this.t,c=this.c;const n=this.N1||N;for(let i=0;i<n;i++){const a=i/n*W,b=Math.min(W,(i+1)/n*W+.004),A=m(a,0),B=m(b,0),dx=(B[0]-A[0])/this.u*n;const k=.8+.2*Math.min(1,Math.abs(dx));this.fill([A,B,m(b,H),m(a,H)],rgb(t.page,k));}
  const q=Array.from({length:n+1},(_,i)=>i/n*W);this.line([...q.map(s=>m(s,0)),...q.reverse().map(s=>m(s,H))],t.edge,1);this.text(m,p<.5?3:5,.75*Math.min(1,Math.abs(p-.5)*5),9,p>.5);}
 shadow(o,a){const c=this.c,t=this.t,l=this.P(-W*o-OV,0,0),r=this.P(W+OV,0,0),y=this.P(0,-.06,0)[1],cx=(l[0]+r[0])/2,rx=(r[0]-l[0])/2*1.12,mid=this.P(0,H/2,0)[1];
  for(const[ry,yy,al]of[[(y-mid)*.8,mid+(y-mid)*.52,.2],[this.u*.12,y,.34]]){c.save();c.translate(cx,yy);c.scale(1,ry/rx);const g=c.createRadialGradient(0,0,rx*.45,0,0,rx*1.08);g.addColorStop(0,t.sh+al*a+')');g.addColorStop(.6,t.sh+al*a*.55+')');g.addColorStop(1,t.sh+'0)');c.fillStyle=g;c.beginPath();c.arc(0,0,rx*1.08,0,7);c.fill();c.restore();}}
 // st: open 0..1, flips [0..1…], accent 0..1, check 0..1, alpha, scale
 draw(st){if((st.alpha??1)<1){const k=document.createElement('canvas');k.width=this.w;k.height=this.h;const b=new Book(k.getContext('2d'),this.w,this.h,'bordo');b.t=this.t;b.draw({...st,alpha:1});this.c.save();this.c.globalAlpha=st.alpha;this.c.drawImage(k,0,0);this.c.restore();return;}const c=this.c,t=this.t,o=cl(st.open);c.save();c.globalAlpha=st.alpha??1;this.tilt=(34)*D2;this.vis=-8;this.u=Math.min(this.w/2.62,this.h/2.02)*(st.scale??1);
  this.cx=W/2*(1-sm(o));const a=o*Math.PI,done=(st.flips||[]).filter(p=>p>=1).length,fl=(st.flips||[]).filter(p=>p>0&&p<1);
  const land=(st.flips||[]).reduce((q,p)=>q+seg(p,.8,1),0)/Math.max(1,(st.flips||[]).length),share=st.left??.3*land;this.tl=T*share;this.tr=T*(1-share);this.z=CT;
  this.shadow(sm(o),1);
  this.cover(0,-0,0);                                                                        // задната корица
  const back=this.cov(0,0,0);
  if(a<Math.PI/2){this.stack(1,this.tr,sm(seg(o,.1,.9)),CT);const m=(s,y)=>this.P(s,y,CT+this.top(s,sm(seg(o,.1,.9)),this.tr));if(o>.02)this.text(m,1,.9);}
  // гръбчето: лентата между двете корици
  const zc=CT+T*(1-sm(seg(o,.35,1)));const zt=zc+CT,sp=[this.P(-.012,-OV,0),this.P(.03,-OV,0),this.P(.03,-OV,zt),this.P(-.012,-OV,zt)];if(a<Math.PI/2){this.fill([this.P(-.012,-OV,0),this.P(-.012,H+OV,0),this.P(-.012,H+OV,zt),this.P(-.012,-OV,zt)],rgb(t.spine,.9));this.fill(sp,rgb(t.spine,1.05));}
  if(a<Math.PI/2){this.cover(a,zc,1);}
  else{this.cover(a,zc*(1-sm(seg(o,.5,1))),1);const oo=1;const ml=this.stack(-1,this.tl,oo,CT);const mr=this.stack(1,this.tr,oo,CT);
   const G=sm(seg(o,.75,1));if(ml)this.text(ml,5,.75,9,true);if(mr){this.text(mr,1,.9,st.check>0?3:(st.accent>0?6:9));}
   // сянката в гънката
   c.save();c.globalAlpha=(st.alpha??1)*.34*G;const g0=this.P(-.13,H/2,CT),g1=this.P(.13,H/2,CT),g=c.createLinearGradient(g0[0],0,g1[0],0);g.addColorStop(0,'rgba(90,60,30,0)');g.addColorStop(.5,'rgba(90,60,30,.75)');g.addColorStop(1,'rgba(90,60,30,0)');
   const e=(x,y)=>this.P(x,y,CT+this.top(x,1,x>0?this.tr:this.tl));this.fill([e(-.13,0),e(-.05,0),e(0,0),e(.05,0),e(.13,0),e(.13,H),e(.05,H),e(0,H),e(-.05,H),e(-.13,H)],g);c.restore();
   if(mr&&st.accent>0)this.stitch(mr,st.accent);
   const L=fl.filter(p=>p>=.5).sort((x,y)=>y-x),R=fl.filter(p=>p<.5).sort((x,y)=>x-y);[...L,...R].forEach(p=>this.leaf(p));
   if(st.check>0&&mr)this.tick(mr,st.check);
   if(G>0)this.ribbon(G,st.accent||0);
   if(st.accent>0)this.spark(st.accent);}
  c.restore();}
 stitch(m,p){const g=this.t.gold,n=9;for(let i=0;i<n;i++){const k=out(seg(p,i/n*.6,i/n*.6+.4));if(!k)continue;const x=.2+i*.08,y=.3,r=(i%2?.02:.04)*k;this.fill([m(x,y+r*1.25),m(x+r,y),m(x,y-r*1.25),m(x-r,y)],g);}}
 ribbon(k,ac){const t=this.t,x=.0,w=.034,l=.2*k,p=(dx,y,z)=>this.P(x+dx,y,z);const z=CT+.03;this.fill([p(-w,.04,z),p(w,.04,z),p(w,-OV-.01,z),p(w,-OV-l,-.02),p(0,-OV-l+.05,-.02),p(-w,-OV-l,-.02),p(-w,-OV-.01,z)],t.rib);}
 spark(p){const c=this.c,g=this.t.gold,k=out(p),fade=1;const b=this.P(0,H,CT+.05);const u=this.u,di=(x,y,r,f)=>{const q=[[x,y-r*1.25],[x+r,y],[x,y+r*1.25],[x-r,y]];f?this.fill(q,g):this.line([...q,q[0]],g,2)};
  c.save();c.globalAlpha*=seg(p,0,.35);const y=b[1]-u*(.08+.12*k);di(b[0],y,u*.062*k,1);for(const s of[-1,1]){di(b[0]+s*u*.16*k,y+u*.035,u*.032*k,1);di(b[0]+s*u*.27*k,y+u*.085,u*.018*k,1);}c.restore();}
 tick(m,p){const t=this.t,A=[.3,.62],B=[.46,.44],C=[.76,.86],L=seg(p,0,.35),R=seg(p,.35,1),mix=(a,b,k)=>m(a[0]+(b[0]-a[0])*k,a[1]+(b[1]-a[1])*k);const q=[m(...A),mix(A,B,L)];if(R)q.push(mix(B,C,out(R)));this.line(q,t.ok,11);}
}
const V={
 full:{ms:1400,name:'Пълна',f:t=>({alpha:seg(t,0,150),scale:(.9+.1*out(seg(t,0,220)))*(1+.025*Math.sin(Math.PI*seg(t,1050,1400))),open:io(seg(t,180,680)),flips:[io(seg(t,640,960)),io(seg(t,740,1060))],accent:seg(t,1000,1330)})},
 mini:{ms:450,name:'Кратка',f:t=>({open:io(seg(t,0,330)),flips:[io(seg(t,190,450))],accent:0})},
 load:{ms:1800,loop:1,name:'Зареждане',f:t=>({open:1,left:.35,flips:[io(seg(t%1800,0,700)),io(seg(t%1800,550,1250))].map((p,i)=>p>=1?0:p)})},
 ok:{ms:900,name:'Успех',f:t=>({open:io(seg(t,0,360)),flips:[io(seg(t,210,520))],check:seg(t,520,860),accent:0})},
 still:{ms:0,name:'Без движение',f:()=>({open:1,flips:[1,1],accent:1})}};
if(typeof module!=='undefined')module.exports={Book,V,TH};
