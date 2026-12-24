function artUnification(){
  const cx=270,cy=276;
  let s=`<defs>${grain(22)}<radialGradient id="un1" cx=".5" cy=".29" r=".82"><stop offset="0" stop-color="#7cc4de"/><stop offset=".3" stop-color="#3f9cc4"/><stop offset=".62" stop-color="#14608f"/><stop offset="1" stop-color="#0a3a62"/></radialGradient>
  <radialGradient id="un2"><stop offset="0" stop-color="#fffbe6" stop-opacity=".95"/><stop offset=".45" stop-color="#ffeaa8" stop-opacity=".4"/><stop offset="1" stop-color="#ffe08a" stop-opacity="0"/></radialGradient>
  <radialGradient id="un5"><stop offset=".3" stop-color="#fff6d0" stop-opacity=".34"/><stop offset=".95" stop-color="#fff6d0" stop-opacity="0"/></radialGradient><linearGradient id="un3" x2="0" y2="1"><stop offset="0" stop-color="#fff0b4"/><stop offset=".5" stop-color="#e8b84e"/><stop offset="1" stop-color="#a8731c"/></linearGradient>
  <linearGradient id="un4" x2="0" y2="1"><stop offset="0" stop-color="#e3ae42"/><stop offset="1" stop-color="#8e5f16"/></linearGradient><linearGradient id="un6" x2="0" y2="1"><stop offset="0" stop-color="#06304f" stop-opacity="0.75"/><stop offset=".12" stop-color="#06304f" stop-opacity="0"/><stop offset=".42" stop-color="#06304f" stop-opacity="0"/><stop offset=".56" stop-color="#06304f" stop-opacity="0.55"/><stop offset=".85" stop-color="#06304f" stop-opacity="0"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#un1)"/>`;
  let ry='';for(let i=0;i<36;i++){const a=i*10+5,q=i%2?270:360;ry+=`M${cx} ${cy}L${P(cx+q*Math.cos((a-1.8)*D))} ${P(cy+q*Math.sin((a-1.8)*D))}L${P(cx+q*Math.cos((a+1.8)*D))} ${P(cy+q*Math.sin((a+1.8)*D))}Z`;}
  s+=`<path d="${ry}" fill="url(#un5)"/>`;
  s+=`<circle cx="${cx}" cy="${cy}" r="215" fill="url(#un2)"/>`;
  s+=`<rect width="540" height="960" fill="url(#un6)"/>`;
  // златен лавров венец, отворен горе
  const R=168;
  [-1,1].forEach(m=>{let d='';for(let i=0;i<=20;i++){const a=(90-m*(4+i*7.2))*D;d+=(i?'L':'M')+P(cx+R*Math.cos(a))+' '+P(cy+R*Math.sin(a));}
    s+=`<path d="${d}" fill="none" stroke="#9a6a1c" stroke-width="4" stroke-linecap="round"/>`;
    for(let i=1;i<=19;i++){const a=90-m*(4+i*7.4),x=cx+R*Math.cos(a*D),y=cy+R*Math.sin(a*D),l=40-i*.7,t=a-m*90;
      s+=`<g transform="translate(${P(x)} ${P(y)}) rotate(${P(t+m*30)})"><path d="${leaf(l,9)}" fill="url(#un4)"/><path d="M3 0H${P(l-5)}" stroke="#7a5214" stroke-width=".9" opacity=".6"/></g><g transform="translate(${P(x)} ${P(y)}) rotate(${P(t-m*26)})"><path d="${leaf(l-3,8.4)}" fill="url(#un3)"/><path d="M3 0H${P(l-8)}" stroke="#a87824" stroke-width=".9" opacity=".7"/></g>`;}
    const e=(90-m*148)*D;s+=`<path d="${leaf(34,8)}" fill="url(#un3)" transform="translate(${P(cx+R*Math.cos(e))} ${P(cy+R*Math.sin(e))}) rotate(${P(90-m*148-m*90)})"/>`;});
  // двата трицветни гайтана, вързани в прав възел
  const a=25,b=74,Lx=62,r0=52,raw=[];
  const push=(x,y)=>raw.push([x,y]),ease=t=>t*t*(3-2*t);
  for(let x=-310;x<=-Lx;x+=4)push(x,-a-(x<-150?7*Math.sin((x+150)/36):0));
  for(let i=1;i<=30;i++){const t=i/30;push(-Lx+2*Lx*t,-a-(b-a)*ease(t));}
  for(let i=1;i<44;i++){const q=(-90+i*180/44)*D;push(Lx+r0*Math.cos(q),b*Math.sin(q));}
  for(let i=0;i<=30;i++){const t=1-i/30;push(-Lx+2*Lx*t,a+(b-a)*ease(t));}
  for(let x=-Lx-4;x>=-310;x-=4)push(x,a+(x<-150?7*Math.sin((x+150)/36):0));
  // равни стъпки по дължината
  const step=7.4,pts=[];let acc=0;pts.push(raw[0]);
  for(let i=1;i<raw.length;i++){let [x0,y0]=raw[i-1];const [x1,y1]=raw[i];let d=Math.hypot(x1-x0,y1-y0);while(acc+d>=step){const k=(step-acc)/d;x0+=(x1-x0)*k;y0+=(y1-y0)*k;pts.push([x0,y0]);d=Math.hypot(x1-x0,y1-y0);acc=0;}acc+=d;}
  const n=pts.length,w=17,col=['#fbf8ef','#1f8f5c','#d32f33'],dk=['#c9c3b2','#0f5c39','#8e161c'];
  const seg=(mir,i0,i1,sh=1)=>{const pt=i=>{i=Math.max(0,Math.min(n-1.01,i));const j=Math.floor(i),f=i-j,A=pts[j],B=pts[j+1];return [A[0]+(B[0]-A[0])*f,A[1]+(B[1]-A[1])*f];},q=i=>{const p=pt(i),u=pt(i-1),v=pt(i+1),l=Math.hypot(v[0]-u[0],v[1]-u[1])||1;return [p[0],p[1],(v[0]-u[0])/l,(v[1]-u[1])/l];};
    const F=v=>Math.round(v*10)/10,at=(i,o,dy=0)=>{const [x,y,tx,ty]=q(i);return F(cx+mir*(x-ty*o))+' '+F(cy+y+tx*o+dy);};
    const line=(a0,a1,o,dy)=>{let d='M'+at(a0,o,dy);for(let i=a0+1.5;i<a1;i+=1.5)d+='L'+at(i,o,dy);d+='L'+at(a1,o,dy);return d;},part=i1-i0<n-2,m0=part?i0+5:i0,m1=part?i1-4:i1;let o='';
    if(part&&sh)o+=`<path d="${line(m0,m1,0,1)}" fill="none" stroke="#1a1020" stroke-opacity=".2" stroke-width="${w*2+13}"/><path d="${line(m0,m1,0,1)}" fill="none" stroke="#1a1020" stroke-opacity=".28" stroke-width="${w*2+7}"/>`;
    if(!part)o+=`<path d="${line(m0,m1,0,9)}" fill="none" stroke="#062a4a" stroke-opacity=".22" stroke-width="${w*2+4}"/>`;
    o+=`<path d="${line(part?i0+3:i0,part?i1-2:i1,0,0)}" fill="none" stroke="#3a2a22" stroke-width="${w*2+1}"/>`;
    const D3=['','',''];let hi='',lo='';
    for(let i=i0;i<i1;i+=2){const k=((i/2)%3+3)%3;D3[k]+=`M${at(i-2,-w)}Q${at(i-1.4,-w-2)} ${at(i,-w)}Q${at(i+1.6,-2)} ${at(i+3,w)}Q${at(i+2.2,w+2)} ${at(i+1,w)}Q${at(i-.4,2)} ${at(i-2,-w)}Z`;hi+=`M${at(i-.6,-w+5)}L${at(i+.5,-3)}`;lo+=`M${at(i,-w)}Q${at(i+1.6,-2)} ${at(i+3,w)}`;}
    D3.forEach((d,k)=>{if(d)o+=`<path d="${d}" fill="${col[k]}"/>`;});
    return o+`<path d="${lo}" stroke="#2a1a18" stroke-width="1.1" opacity=".5" fill="none"/><path d="${hi}" stroke="#fff" stroke-width="2.6" opacity=".55" fill="none" stroke-linecap="round"/><path d="${line(part?i0+3:i0,part?i1-1:i1,mir>0?w-4:w-4,0)}" stroke="#0a1c30" stroke-width="7" opacity="${part?0:.16}" fill="none"/>`;};
  const near=(x,y)=>{let k=0,m=1e9;pts.forEach((p,i)=>{const d=Math.hypot(p[0]-x,p[1]-y);if(d<m){m=d;k=i;}});return k-k%2;};
  s+=seg(-1,0,n-1)+seg(1,0,n-1);
  const l0=near(Lx+r0*.8,-b*.62),l1=near(Lx+r0*.8,b*.62);s+=seg(-1,l0,l1);
  const ex=cx+Lx+r0;s+=`<path d="M${ex-31} ${cy-a-w-8}h34l6 8h-35zM${ex-18} ${cy-a+w}h37v${2*(a-w)}h-37zM${ex-26} ${cy+a+w}h35l-8 10h-34z" fill="#160c1c" opacity=".34"/>`;
  const t0=near(-Lx-r0-40,-a),t1=near(-Lx-r0+36,-a),u0=near(-Lx-r0+36,a),u1=near(-Lx-r0-36,a);s+=seg(-1,t0,t1,0)+seg(-1,u0,u1,0);
  s+=sparkle(70,112,9,'#fff3c4',.85)+sparkle(474,104,7,'#fff3c4',.8)+sparkle(494,430,6,'#fff3c4',.6)+sparkle(46,424,7,'#fff3c4',.6)+sparkle(270,112,8,'#fff',.9);
  const M=["....yy......","...yyyy...w.","yyyy..yyyygg","...yyyy...r.","....yy......"];
  return s+grainRect(22,.12)+bands(M,{y:'#f2cb68',w:'#fff',g:'#49b37f',r:'#f0605c'},4);
}
card({
  id: 'unification', art: artUnification, top: 490,
  colors: { ink: '#eaf4fa', title: '#fffaf0', accent: '#f6d27a', muted: '#cfe2ee', line: 'rgba(246,210,122,.4)', head: '#fff1c4', seal: '#f2cb68', panel: 'rgba(0,20,45,.2)', leaf: '#0a3a62' },
  demo: { h: 'Честит Ден<br>на Съединението!', w: 'Нека помним: най-големите неща постигаме, когато сме заедно. Бъдете здрави и единни!', l: 'На 6 септември 1885 г. Княжество България и Източна Румелия се съединяват — дело на самите българи, начело със Захари Стоянов и БТЦРК.' },
});
