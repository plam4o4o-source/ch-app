(()=>{
const at=(x,y,r,k,inner)=>`<g transform="translate(${P(x)} ${P(y)})${r?` rotate(${P(r)})`:''}${k&&k!==1?` scale(${P(k)})`:''}">${inner}</g>`;
const pol=(cx,cy,R,a)=>[cx+R*Math.cos(a*D),cy+R*Math.sin(a*D)];
const rg=(id,...st)=>`<radialGradient id="${id}">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</radialGradient>`;
const rgAt=(id,cx,cy,r,...st)=>rg(id,...st).replace('<radialGradient',`<radialGradient cx="${cx}" cy="${cy}" r="${r}"`);
const lg=(id,...st)=>`<linearGradient id="${id}" x2="0" y2="1">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</linearGradient>`;
const dots=(pts,w,c,o)=>`<path d="${pts.map(([x,y])=>`M${P(x)} ${P(y)}h.1`).join('')}" stroke="${c}" stroke-width="${w}" stroke-linecap="round" fill="none"${o?` opacity="${o}"`:''}/>`;
// по-лек запис: един знак след запетаята и общ заоблен край на линиите
const slim=s=>{const n=(t,q)=>t.replace(/-?\d*\.\d+/g,v=>String(Math.round(v*q)/q).replace(/^(-?)0\./,'$1.'));return '<g stroke-linecap="round">'+s.replace(/ stroke-linecap="round"/g,'').replace(/ d="([^"]*)"/g,(m,d)=>` d="${n(d,10).replace(/ +(?=[-A-Za-z])/g,'').replace(/([A-Za-z]) +/g,'$1')}"`).replace(/translate\([^)]*\)/g,m=>n(m,10))+'</g>';};
// лентите горе и долу: всеки ред клетки е къса дебела черта — много по-кратък път от квадратчета
const ribbon=(m,c1,c2,cell=3)=>[[10,c1],[950-m.length*cell,c2||c1]].map(([y,c])=>{const o={};m.forEach((row,j)=>{const w=row.length;for(let i=0,N=540/cell;i<N;){const ch=row[i%w];let k=i;while(k<N&&row[k%w]===ch)k++;if(ch!=='.')(o[ch]=o[ch]||[]).push(`M${i*cell} ${y+(j+.5)*cell}h${(k-i)*cell}`);i=k;}});return Object.entries(o).map(([k,v])=>`<path d="${v.join('')}" stroke="${c[k]}" stroke-width="${cell}" fill="none"/>`).join('');}).join('');
const ringShade=(cx,cy,R,c,o)=>[34,24,14].map(w=>`<circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="${c}" stroke-width="${w}" opacity="${o}"/>`).join('');
// мак отпред, r≈34
function poppy(g1,g2,ln){
  const pt='M0 0C-20-6-34-20-26-31C-20-38-13-31-7-35C-2-38 4-33 9-35C17-38 24-34 27-28C32-18 18-5 0 0Z';
  let s='';[[0,g1],[180,g1],[90,g2],[272,g2]].forEach(([a,g])=>s+=`<path d="${pt}" fill="${g}" stroke="${ln}" stroke-width=".8" stroke-opacity=".5" transform="rotate(${a})"/>`);
  let f='';for(const a of [90,272,0,180])for(const q of [-18,-7,6,17]){const [x,y]=pol(0,0,15,a-90+q),[u,v]=pol(0,0,27,a-90+q*1.15);f+=`M${P(x)} ${P(y)}L${P(u)} ${P(v)}`;}
  s+=`<path d="${f}" stroke="${ln}" stroke-width=".9" stroke-opacity=".4" fill="none"/>`;
  for(let k=0;k<4;k++)s+=`<ellipse cy="-9" rx="6" ry="6.5" fill="#241420" transform="rotate(${k*90})"/>`;
  const st=[];for(let k=0;k<18;k++)st.push(pol(0,0,k%2?11.5:9,k*20));
  return s+dots(st,2.6,'#17101a')+`<circle r="6" fill="#9db26a"/><path d="M0-5.5V5.5M-4.8-2.8L4.8 2.8M-4.8 2.8L4.8-2.8" stroke="#4c5a2c" stroke-width="1.3"/>`;
}
// метличина, r≈27
function cornflower(a,b,c){
  const f='M0 0L-3.5-12C-6-17-8-20-9.5-24L-4.6-20.5L-2.6-27L0-21.5L2.6-27L4.6-20.5L9.5-24C8-20 6-17 3.5-12Z';
  let s='';for(let k=0;k<9;k++)s+=`<path d="${f}" fill="${k%2?a:b}" transform="rotate(${k*40})"/>`;
  let q='';for(let k=0;k<14;k++){const [x,y]=pol(0,0,k%2?10.5:7.5,k*25.7);q+=`M0 0L${P(x)} ${P(y)}`;}
  const t=[];for(let k=0;k<14;k++)t.push(pol(0,0,k%2?10.5:7.5,k*25.7));
  return s+`<circle r="7" fill="${c}"/><path d="${q}" stroke="${c}" stroke-width="1.8" stroke-linecap="round"/>`+dots(t,2.2,'#f3d9ff',.9);
}
// лайка / маргаритка, r≈R
function daisy(R,n=14,line='#a9b3c2',sh='#e1e7ef'){
  const ring=(L,off)=>{let d='';for(let k=0;k<n;k++){const [x,y]=pol(0,0,L,off+k*360/n);d+=`M0 0L${P(x)} ${P(y)}`;}return d;},w=R*.27,L=R-w/2;
  const ln=(d,c,q)=>`<path d="${d}" stroke="${c}" stroke-width="${P(q)}" stroke-linecap="round" fill="none"/>`,a=ring(L*.98,180/n),b=ring(L,0),t=[];for(let k=0;k<12;k++)t.push(pol(-R*.02,-R*.03,R*.06*Math.sqrt(k)*1.25,k*137.5));
  return ln(a,line,w+1.2)+ln(a,sh,w)+ln(b,line,w+.8)+ln(b,'#fff',w-.7)+`<circle r="${P(R*.32)}" cy="${P(R*.03)}" fill="#c98412"/><circle r="${P(R*.29)}" fill="#f6b92b"/>`+dots(t,P(R*.06),'#fde07a');
}
const N_rosette=["..aa.aa.....",".a.aaa.a....","aa.aba.aa.b.",".aabbbaa.bbb","aa.aba.aa.b.",".a.aaa.a....","..aa.aa....."];
// Лятна поляна: мак, метличина, лайка и треви
function artMeadow(){
  let s=`<defs>${grain(25)}${rgAt('meA',.5,.28,.9,[0,'#fffdf0'],[.45,'#fff0b0'],[1,'#f7cf63'])}${rg('meB',[0,'#fff',.95],[1,'#fff',0])}${rgAt('meC',.5,1,1,[0,'#8f1412'],[.5,'#d3261d'],[1,'#f0523a'])}${rgAt('meD',.5,1,1,[0,'#a11813'],[.5,'#e33a26'],[1,'#ff7a55'])}${lg('meE',[0,'#3a5fd0'],[1,'#1d2f86'])}</defs>
  <rect width="540" height="960" fill="url(#meA)"/><circle cx="270" cy="258" r="230" fill="url(#meB)"/>`;
  const cx=270,cy=264,R=150,on=(a,d,r,k,h)=>{const [x,y]=pol(cx,cy,R+d,a);return at(x,y,a+180+r,k,h);};
  s+=`<g transform="translate(4 8)">${ringShade(cx,cy,R,'#9a7a1c',.08)}</g>`;
  // усукани треви за основа
  const g=['#4f8f3c','#7ab04a','#3a7434','#a3c95a'];
  g.forEach((c,q)=>{let d='';for(let k=0;k<26;k++){const a=k*360/26+q*3.4,[x,y]=pol(cx,cy,R-9+q*5,a),[u,v]=pol(cx,cy,R+(q%2?16:-15),a+17),[m,n]=pol(cx,cy,R+(q%2?-2:6),a+9);d+=`M${P(x)} ${P(y)}Q${P(m)} ${P(n)} ${P(u)} ${P(v)}`;}s+=`<path d="${d}" stroke="${c}" stroke-width="4.2" fill="none" stroke-linecap="round"/>`;});
  // тревни класчета и листа навън
  const grass=()=>{const A=[],B=[];for(let k=0;k<7;k++){A.push([-3.4+k*.2,-26-k*5]);B.push([3.4-k*.2,-28-k*5]);}return `<path d="M0 0Q-3-24 0-62" stroke="#7a9a3e" stroke-width="1.7" fill="none"/>`+dots(A,4.4,'#b9a24a')+dots(B,4.4,'#d9c46a');};
  const bell=()=>`<path d="M0 0C-3-20 2-34 0-52" stroke="#4f8f3c" stroke-width="2" fill="none"/>`+[[0,-54,0],[-7,-38,-50],[7,-28,50]].map(([x,y,a])=>at(x,y,a,1,`<path d="M-5 0C-7-8-8-13-10-17L-5-14L0-18L5-14L10-17C8-13 7-8 5 0C3 3-3 3-5 0Z" fill="#8f6fd6"/><path d="M0 1C4 3 5 0 5 0C7-8 8-13 10-17L5-14L0-18Z" fill="#6f4fb8"/>`)).join('');
  for(let i=0;i<9;i++){const a=i*40-70;s+=on(a+9,2,-34,1,grass())+on(a+20,-6,24,.84,grass())+on(a+28,4,-40,1,bell());}
  const feather=(L)=>{let d=`M0 0V${-L}`;for(let k=1;k<7;k++){const y=-L*k/7.5,q=11-k;d+=`M0 ${P(y)}l${-q} ${-q*.8}M0 ${P(y)}l${q} ${-q*.8}`;}return `<path d="${d}" stroke="#5f9a44" stroke-width="1.9" fill="none" stroke-linecap="round"/>`;};
  for(let i=0;i<10;i++){const a=i*36+12;s+=on(a,i%2?6:-6,i%2?-50:40,1,feather(34));}
  const PO=k=>poppy('url(#meC)','url(#meD)','#7a100c'),CO=()=>cornflower('#4a6ee6','#2f4fc0','#5a2f9a'),DA=()=>daisy(24);
  const pbud=()=>`<path d="M0 0C-10-10-6-26 4-28C12-30 16-20 13-13" stroke="#5f8a3c" stroke-width="2.2" fill="none"/><ellipse cx="13" cy="-4" rx="6.5" ry="10" fill="#6f9a48"/><path d="M13-14C18-8 18 0 13 6C11 0 11-8 13-14Z" fill="#e33a26"/>`;
  s+=on(-128,14,-20,1.1,pbud())+on(-8,14,-30,1.1,pbud())+on(52,12,-40,1,pbud())+on(196,14,-24,1.05,pbud());
  // цветята на групи — без повторен ритъм
  [[-104,'D',.86,8],[-78,'C',.92,-4],[-58,'P',.98,3],[-36,'D',1.08,-3],[-22,'C',.8,10],[-46,'C',.72,-24],[4,'P',.74,0],[22,'D',.86,2],[38,'C',.98,-4],[60,'D',.7,-6],[78,'C',.84,8],[98,'P',1.2,2],[124,'D',1.14,2],[112,'C',.74,-28],[142,'C',.98,-2],[160,'D',.8,8],[178,'P',.8,-2],[198,'D',.92,-4],[214,'C',.88,6],[234,'P',.9,0],[-92,'D',.6,-16],[84,'D',.66,24],[132,'D',.56,30],[-68,'D',.56,28],[186,'C',.6,24],[12,'D',.56,-20]].forEach(([a,t,k,d],i)=>{const [x,y]=pol(cx,cy,R+d,a);s+=`<circle cx="${P(x+2)}" cy="${P(y+4)}" r="${P((t==='P'?32:23)*k)}" fill="#4a4a10" opacity=".14"/>`+at(x,y,i*37,k,t==='P'?PO():t==='C'?CO():DA());});
  // калинка
  s+=at(420,316,24,.9,`<path d="M-9-3L-14-7M-10 2L-16 2M-8 7L-13 12M9-3L14-7M10 2L16 2M8 7L13 12" stroke="#1d1410" stroke-width="1.6" stroke-linecap="round"/><circle cy="-10" r="6" fill="#1d1410"/><ellipse rx="10.5" ry="11.5" fill="#d8281e"/><path d="M0-11.5V11.5" stroke="#1d1410" stroke-width="1.5"/>`+dots([[-5,-4],[5,-4],[-5.5,4],[5.5,4]],4,'#1d1410')+dots([[-3,-13],[3,-13]],2,'#fff'));
  // пеперуда
  s+=at(458,122,24,1,`<path d="M0 0C-8-22-32-26-34-12C-35 0-18 6 0 2C-14 6-22 16-14 22C-6 26 0 12 0 2C0 12 6 26 14 22C22 16 14 6 0 2C18 6 35 0 34-12C32-26 8-22 0 0Z" fill="#5f86ee"/><path d="M-6-4C-14-16-26-18-28-11C-27-3-16 0-6-1ZM6-4C14-16 26-18 28-11C27-3 16 0 6-1Z" fill="#a9c2ff"/><path d="M0-8V12M0-8C-2-14-5-17-8-18M0-8C2-14 5-17 8-18" stroke="#26306a" stroke-width="2" stroke-linecap="round" fill="none"/>`);
  s+=initialSlot({x:270,y:298,size:152,fill:'url(#meE)'})+dateSlot({x:270,y:337,size:10.5,spacing:3.4,fill:'#8f2414'});
  return slim(s)+grainRect(25,.12)+ribbon(N_rosette,{a:'#d3301f',b:'#2f4fc0'});
}
card({
  id: 'w_meadow', art: artMeadow, top: 492,
  colors: { ink: '#3d3414', title: '#22358f', accent: '#b02a18', muted: '#5c4f1e', line: 'rgba(34,53,143,.26)', head: '#5a4408', seal: '#22358f', panel: 'rgba(255,255,255,.5)', leaf: '#ffe48a' },
  demo: { h: 'Честит имен ден!', to: 'За Калина и Петко', w: 'Нека празникът ви е шарен като лятна поляна, а поводите за усмивка — безброй!', l: 'През лятото поляните край селото цъфтят с макове, метличини и лайка — билките и цветята, от които момичетата вият венци.' },
});
})();
