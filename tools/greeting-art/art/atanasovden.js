function artAtanas(){
  let s=`<defs>${grain(43)}<linearGradient id="at1" x2="0" y2="1"><stop offset="0" stop-color="#8f86c0"/><stop offset=".22" stop-color="#d3b2cf"/><stop offset=".4" stop-color="#fbd3b4"/><stop offset=".48" stop-color="#ffe9c6"/></linearGradient>
  <radialGradient id="at2"><stop offset="0" stop-color="#fff2b8" stop-opacity=".95"/><stop offset=".5" stop-color="#ffd27a" stop-opacity=".45"/><stop offset="1" stop-color="#ffc56a" stop-opacity="0"/></radialGradient>
  <radialGradient id="at3" cx=".42" cy=".36" r=".72"><stop offset="0" stop-color="#fff4c0"/><stop offset=".55" stop-color="#ffd266"/><stop offset="1" stop-color="#f2a53a"/></radialGradient>
  <linearGradient id="at4" x2="0" y2="1"><stop offset="0" stop-color="#ffffff"/><stop offset=".3" stop-color="#eee9f6"/><stop offset="1" stop-color="#dcd5ec"/></linearGradient>
  <linearGradient id="at5" x2="0" y2="1"><stop offset="0" stop-color="#fdf0ea"/><stop offset="1" stop-color="#b9a9d6"/></linearGradient>
  <linearGradient id="at6" x2="0" y2="1"><stop offset="0" stop-color="#e9d9ee"/><stop offset="1" stop-color="#9f92c8"/></linearGradient>
  <radialGradient id="at7"><stop offset="0" stop-color="#ffdc85" stop-opacity=".8"/><stop offset="1" stop-color="#ffdf8f" stop-opacity="0"/></radialGradient></defs>
  <rect width="540" height="960" fill="url(#at1)"/>`;
  const cx=270,cy=226,r=rnd(31);
  s+=`<circle cx="${cx}" cy="${cy}" r="270" fill="url(#at2)"/>`;
  for(let i=0;i<32;i++){const a=i*11.25,L=i%2?196:250;s+=`<path d="M0 -118L-5.500 -${118}L0 -${L}L5.500 -118Z" fill="#fff3c4" opacity="${i%2?.45:.6}" transform="translate(${cx} ${cy}) rotate(${a})"/>`;}
  // планините
  s+=`<path d="M0 392L60 344L112 366L176 318L232 356L300 330L352 360L420 306L476 350L540 322V480H0Z" fill="url(#at6)"/><path d="M176 318L200 342L186 340L172 358L158 340L148 340ZM420 306L446 332L430 330L416 350L402 328L392 330ZM60 344L78 356L62 358L50 366L44 358Z" fill="#fff" opacity=".85"/>`;
  s+=`<path d="M0 420C80 378 160 382 240 402C330 424 430 384 540 372V500H0Z" fill="url(#at5)"/>`;
  // слънцето — медальон, с венец от снежинки
  const flake=(x,y,q,a,c='#fff',o=1)=>{let d='';for(let k=0;k<6;k++){const b=(k*60)*D,p=(u,v)=>P(u*Math.cos(b)-v*Math.sin(b))+' '+P(u*Math.sin(b)+v*Math.cos(b));d+=`M0 0L${p(16,0)}M${p(8,0)}L${p(12.5,4.5)}M${p(8,0)}L${p(12.5,-4.5)}M${p(4.5,0)}L${p(7,2.8)}M${p(4.5,0)}L${p(7,-2.8)}`;}return `<path d="${d}" transform="translate(${P(x)} ${P(y)}) rotate(${a}) scale(${q})" stroke="${c}" stroke-width="1.9" stroke-linecap="round" fill="none" opacity="${o}"/>`;};
  s+=`<circle cx="${cx}" cy="${cy}" r="152" fill="#8d6fb0" opacity=".16"/><circle cx="${cx}" cy="${cy}" r="152" fill="none" stroke="#fff" stroke-width="1.4" opacity=".8"/>`;
  s+=`<circle cx="${cx}" cy="${cy}" r="112" fill="#fff" opacity=".55"/><circle cx="${cx}" cy="${cy}" r="104" fill="url(#at3)"/><circle cx="${cx}" cy="${cy}" r="96" fill="none" stroke="#c9761f" stroke-width="1.3" opacity=".6"/>`;
  for(let i=0;i<48;i++){const a=i*7.5*D;s+=`<circle cx="${P(cx+91*Math.cos(a))}" cy="${P(cy+91*Math.sin(a))}" r="${i%4?1:2}" fill="#c9761f" opacity=".65"/>`;}
  for(let i=0;i<12;i++){const a=(i*30+15)*D;s+=flake(cx+132*Math.cos(a)+1,cy+132*Math.sin(a)+1.5,i%2?.92:1.12,i*30,'#6d57a0',.55)+flake(cx+132*Math.cos(a),cy+132*Math.sin(a),i%2?.92:1.12,i*30);}
  // снегът отпред и златната пътека
  s+=`<path d="M0 440C120 398 200 432 290 428C390 424 450 398 540 410V960H0Z" fill="url(#at4)"/><ellipse cx="270" cy="470" rx="190" ry="44" fill="url(#at7)"/>`;
  for(let i=0;i<11;i++){const y=446+i*5,w=20+i*5;s+=`<path d="M${P(270-w+(r()-.5)*30)} ${y}h${P(w*(.6+r()))}" stroke="#fff" stroke-width="1.6" stroke-linecap="round" opacity="${P(.75-i*.03)}"/>`;}
  s+=`<path d="M-4 456C70 428 120 446 176 470M544 440C480 430 420 446 372 474" stroke="#c3b5dd" stroke-width="2.4" fill="none" opacity=".7"/>`;
  // натежали от сняг ели
  const fir=(x,y,h,f,n=4)=>{let o=`<ellipse cx="${x+f*18}" cy="${y+1}" rx="${P(h*.32)}" ry="${P(h*.04)}" fill="#8f7fbd" opacity=".45"/><rect x="${x-h*.025}" y="${y-h*.1}" width="${P(h*.05)}" height="${P(h*.11)}" fill="#5a4060"/>`;
    for(let k=0;k<n;k++){const w=h*(.29-k*.23/n),t=y-h*.07-k*h*.8/n,p=h*1.3/n;
      o+=`<path d="M${P(x-w)} ${P(t)}Q${P(x-w*.4)} ${P(t-p*.4)} ${x} ${P(t-p)}Q${P(x+w*.4)} ${P(t-p*.4)} ${P(x+w)} ${P(t)}Q${P(x+w*.66)} ${P(t+h*.03)} ${P(x+w*.45)} ${P(t-1)}Q${P(x+w*.2)} ${P(t+h*.035)} ${x} ${P(t)}Q${P(x-w*.2)} ${P(t+h*.035)} ${P(x-w*.45)} ${P(t-1)}Q${P(x-w*.66)} ${P(t+h*.03)} ${P(x-w)} ${P(t)}Z" fill="${k%2?'#4b5488':'#424a7c'}"/>
      <path d="M${P(x-w)} ${P(t)}Q${P(x-w*.4)} ${P(t-p*.4)} ${x} ${P(t-p)}Q${P(x+w*.4)} ${P(t-p*.4)} ${P(x+w)} ${P(t)}Q${P(x+w*.6)} ${P(t-p*.3)} ${P(x+w*.4)} ${P(t-p*.12)}Q${P(x+w*.2)} ${P(t-p*.42)} ${x} ${P(t-p*.2)}Q${P(x-w*.2)} ${P(t-p*.42)} ${P(x-w*.4)} ${P(t-p*.12)}Q${P(x-w*.6)} ${P(t-p*.3)} ${P(x-w)} ${P(t)}Z" fill="#fdfaff"/>
      <path d="M${x} ${P(t-p)}Q${P(x+f*w*.4)} ${P(t-p*.4)} ${P(x+f*w)} ${P(t)}Q${P(x+f*w*.6)} ${P(t-p*.3)} ${P(x+f*w*.4)} ${P(t-p*.12)}Q${P(x+f*w*.3)} ${P(t-p*.5)} ${x} ${P(t-p)}Z" fill="#b9aadb" opacity=".55"/>`;}
    return o;};
  s+=fir(124,428,80,-1)+fir(424,418,88,1)+fir(172,424,44,-1,3)+fir(376,424,50,1,3)+fir(56,452,190,-1,5)+fir(490,444,178,1,5);
  // замръзналият клон с висулки
  for(let i=0;i<34;i++){const x=r()*540,y=70+r()*350;if(Math.hypot(x-cx,y-cy)<160)continue;s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(1+r()*2)}" fill="#fff" opacity="${P(.5+r()*.45)}"/>`;}
  s+=flake(60,120,.9,10,'#fff',.8)+flake(482,112,1.05,20,'#fff',.8)+flake(34,226,.6,0,'#fff',.75)+flake(508,214,.6,12,'#fff',.75);
  s+=`${initialSlot({x:270,y:262,size:140,fill:'#8a3a12'})}${dateSlot({x:270,y:292,size:10,spacing:2.6,fill:'#7d3712'})}`;
  const m=["...a...b....","a..a..aba...",".a.a.a.b.c..","..aaa....c..",".a.a.a.b.c..","a..a..aba...","...a...b...."];
  return s+grainRect(43,.1)+band(10,m,{a:'#fff',b:'#ffe08a',c:'#fff'},3)+band(929,m,{a:'#7a68ad',b:'#d58a2c',c:'#7a68ad'},3);
}
card({
  id: 'atanasovden', art: artAtanas, top: 494,
  colors: { ink: '#43375f', title: '#3f2c6b', accent: '#9a4a12', muted: '#5b4d78', line: 'rgba(90,70,140,.28)', head: '#3d2f63', seal: '#4b3a7e', panel: 'rgba(255,255,255,.5)', leaf: '#ffd266' },
  demo: { h: 'Честит<br>Атанасовден!', to: 'За Наско и Таня', w: 'Слънцето вече надвива зимата. Нека топлината му стигне до дома ви — със здраве и добри дни!', l: 'Празникът се смята за среда на зимата. В народните представи свети Атанас облича копринена риза и вика: „Иди си, зимо, идвай, лято!“' },
});
