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
// лист с тъмна половина и жилка; сочи надясно
const leaf2=(l,w,a,b,v)=>`<path d="${leaf(l,w)}" fill="${a}"/><path d="M0 0C${P(l*.3)} ${w} ${P(l*.7)} ${w} ${l} 0Z" fill="${b}"/>${v?`<path d="M0 0H${P(l*.86)}" stroke="${v}" stroke-width=".9" fill="none"/>`:''}`;
const ringShade=(cx,cy,R,c,o)=>[34,24,14].map(w=>`<circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="${c}" stroke-width="${w}" opacity="${o}"/>`).join('');
const LEAFR="M50 4 Q56 13 60 19 Q63 23 64 27 Q73 20 84 21 Q80 31 74 39 Q84 43 92 52 Q80 57 68 57 Q59 59 55 66 Q53 70 53 73 Q51 75 50 75Z";
// яворов лист; начало — в основата на дръжката, сочи нагоре, височина ≈71
const maple=(a,b,v)=>`<g transform="translate(-50 -75)"><path d="M50 72C50 82 46 90 38 96" stroke="${b}" stroke-width="3" fill="none" stroke-linecap="round"/><path d="${LEAF}" fill="${a}"/><path d="${LEAFR}" fill="${b}" opacity=".55"/><path d="M50 75V13M50 61L78 26M50 61L82 52M50 61L22 26M50 61L18 52M50 44L58 35M50 44L42 35M50 30L55 23M50 30L45 23M61 47L71 45M39 47L29 45M61 47V37M39 47V37" stroke="${v}" stroke-width="1.3" stroke-opacity=".75" fill="none" stroke-linecap="round"/></g>`;
function berries(pts,r,g,dk){let s='';pts.forEach(([x,y])=>s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${r}" fill="${g}"/>`);
  return s+dots(pts.map(([x,y])=>[x-r*.32,y-r*.36]),P(r*.42),'#fff',.6)+dots(pts.map(([x,y])=>[x+r*.3,y+r*.42]),P(r*.4),dk,.75);}
const N_steps=["a.........a.","aa..bbb..aa.","aaa..b..aaa.",".aaa...aaa..","..aaa.aaa..c","b..aaaaa..b.","bb..aaa..bb.","b....a....b."];
// Есенен венец: яворови листа и офика
function artAut(){
  let s=`<defs>${grain(27)}${rgAt('wuA',.5,.28,.85,[0,'#7a3a5c'],[.45,'#4a1d3c'],[1,'#220b1e'])}${rg('wuB',[0,'#ffb978',.42],[1,'#ffb978',0])}${lg('wuC',[0,'#ffe3a4'],[.55,'#f6b04a'],[1,'#d9772a'])}${rg('wuD',[0,'#ff9a5c'],[.55,'#e8432a'],[1,'#a01c1a'])}${rg('wuE',[0,'#d9a45e'],[1,'#8a5426'])}</defs>
  <rect width="540" height="960" fill="url(#wuA)"/><circle cx="270" cy="252" r="240" fill="url(#wuB)"/>`;
  const cx=270,cy=266,R=148;
  s+=`<g transform="translate(5 9)">${ringShade(cx,cy,R,'#14040f',.13)}</g><circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="#5a3426" stroke-width="7"/>`;
  const C=[['#e8862c','#b8501a','#ffe0a0'],['#c93a28','#8f1c1e','#ffb890'],['#f2b53c','#cc8420','#fff2b8'],['#a82a3a','#701428','#ff9f90'],['#d9632a','#a03a18','#ffd090'],['#b8a03c','#7f7424','#f3ecae']];
  // листа по пръстена: наклонени навън, два реда
  for(let i=0;i<16;i++){const a=i*22.5+8,[x,y]=pol(cx,cy,R-8,a);s+=at(x,y,a+90+(i%2?52:-46),.66,maple(...C[(i*5+2)%6]));}
  // листа на офика — перести
  const pin=(c1,c2)=>{let o=`<path d="M0 0V-62" stroke="#7a3a20" stroke-width="2.2" stroke-linecap="round"/>`;for(let k=0;k<5;k++){const y=-10-k*11;o+=`<g transform="translate(0 ${y})"><g transform="rotate(-28)">${leaf2(21-k*.8,4.6,c1,c2)}</g><g transform="rotate(-152)">${leaf2(21-k*.8,4.6,c1,c2)}</g></g>`;}return o+`<g transform="translate(0 -60) rotate(-90)">${leaf2(19,4.6,c1,c2)}</g>`;};
  [[-122,30],[-40,-34],[38,40],[142,-36],[92,70],[-8,-60],[180,48]].forEach(([a,t],i)=>s+=at(...pol(cx,cy,R+4,a),a+90+t,.92,pin(...(i%2?['#e0702c','#b0461c']:['#c9a83c','#94801f']))));
  for(let i=0;i<11;i++){const a=i*360/11-90,k=i?[1,.82,.92][i%3]:.8,[x,y]=pol(cx,cy,R+(i%2?4:-4),a);s+=at(x+2,y+4,a+90+(i%2?20:-22),k,`<g transform="translate(-50 -75)"><path d="${LEAF}" fill="#1a0614" opacity=".3"/></g>`)+at(x,y,a+90+(i%2?20:-22),k,maple(...C[(i*4+(i>5?1:0))%6]));}
  // гроздове офика
  const row=(a,d,r,k)=>{const q=[],rr=rnd(Math.abs(a)*3+7);[[0,0],[10,2],[-10,3],[5,10],[-5,11],[15,11],[-15,12],[0,19],[10,20],[-10,20],[5,28],[-4,28]].forEach(([x,y])=>q.push([x+rr()*2-1,y+rr()*2-1]));const [x,y]=pol(cx,cy,R+d,a);let st='M0-16V-4';q.forEach(([u,v])=>st+=`M0-6Q${P(u*.5)} ${P(v*.3-4)} ${P(u)} ${P(v)}`);return at(x,y,r,k,`<path d="${st}" stroke="#7a4a2a" stroke-width="1.8" fill="none"/>`+berries(q,6.6,'url(#wuD)','#5a0c10'));};
  s+=row(90,2,0,1.2)+row(72,8,-20,.98)+row(108,8,20,.98)+row(-148,0,24,1)+row(-34,2,-24,1)+row(16,4,-14,.9)+row(-92,-2,8,.86)+row(166,4,12,.88);
  // жълъди
  const ac=(a,d,r,k)=>at(...pol(cx,cy,R+d,a),r,k,`<path d="M-10 0C-11 14-5 24 0 28C5 24 11 14 10 0Z" fill="url(#wuE)"/><path d="M-5 4C-6 12-3 18-1 21" stroke="#ffe3b0" stroke-width="2.4" stroke-opacity=".7" fill="none" stroke-linecap="round"/><path d="M-13 2C-14-8 14-8 13 2C8 6-8 6-13 2Z" fill="#5f3a1c"/><path d="M0-6V-13" stroke="#5f3a1c" stroke-width="3" stroke-linecap="round"/>`);
  s+=ac(50,2,-40,.95)+ac(44,-8,-66,.85)+ac(130,2,40,.95)+ac(-64,-2,160,.85)+ac(-120,-6,190,.85);
  [[70,140,-30,.36,0],[474,120,40,.34,2],[54,404,110,.3,1],[490,390,-80,.34,4],[508,250,20,.24,0],[34,270,-60,.26,2]].forEach(([x,y,a,k,c])=>s+=at(x,y,a,k,maple(...C[c])));
  s+=initialSlot({x:270,y:300,size:152,fill:'url(#wuC)'})+dateSlot({x:270,y:339,size:10.5,spacing:3.4,fill:'#ffe0b0'});
  return slim(s)+grainRect(27)+ribbon(N_steps,{a:'#f2a83c',b:'#d8432e',c:'#ffe3a4'});
}
card({
  id: 'w_autumn', art: artAut, top: 494,
  colors: { ink: '#f8e9ec', title: '#fff2dc', accent: '#ffbe62', muted: '#e6cdd2', line: 'rgba(255,190,98,.4)', head: '#ffdca0', seal: '#f6b04a', panel: 'rgba(20,0,14,.22)', leaf: '#4a1d3c' },
  demo: { h: 'Честит имен ден!', to: 'За Димитър и Димитрина', w: 'Нека есента ви донесе богата трапеза, топли срещи и спокойствие за цялата зима!', l: 'След прибраната реколта идва времето на есенните именни дни — тогава домовете се отварят за гости, а виното е вече младо.' },
});
})();
