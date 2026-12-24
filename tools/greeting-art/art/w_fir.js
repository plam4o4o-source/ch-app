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
// иглолистно клонче по права от 0 до L (сочи нагоре): c — цветове отдолу нагоре
function needles(L,w,cs,stem,step=3.2){
  let s=`<path d="M0 0V${-L}" stroke="${stem}" stroke-width="2.6" stroke-linecap="round"/>`;
  cs.forEach(([c,sw,k,off])=>{let d='';for(let y=off;y<L;y+=step*cs.length*.72){const t=y/L,q=w*k*(1-t*.62)*(.75+.25*Math.min(1,t*6));d+=`M${P(-q)} ${P(-y-q*.72)}L0 ${P(-y)}L${P(q)} ${P(-y-q*.72)}`;}d+=`M0 ${-L}V${P(-L-w*.42)}`;s+=`<path d="${d}" stroke="${c}" stroke-width="${sw}" stroke-linecap="round" fill="none"/>`;});
  return s;
}
// шишарка, виси надолу; височина ≈62
function cone(g,ln,fr){
  let s=`<path d="M0-6V2" stroke="${ln}" stroke-width="4" stroke-linecap="round"/><path d="M0 0C-24 4-20 44 0 62C20 44 24 4 0 0Z" fill="${ln}"/>`,f='';
  const rows=[[56,1,6],[49,2,8],[41,3,9],[33,3,10.5],[25,4,10],[17,4,10],[9,3,10.5],[3,2,9]];
  rows.forEach(([y,n,w],j)=>{for(let k=0;k<n;k++){const x=(k-(n-1)/2)*w*1.05;s+=`<path d="M${P(x-w*.62)} ${y-5}C${P(x-w*.66)} ${y+4} ${P(x-w*.2)} ${y+8} ${P(x)} ${y+8.5}C${P(x+w*.2)} ${y+8} ${P(x+w*.66)} ${y+4} ${P(x+w*.62)} ${y-5}Z" fill="${g}" stroke="${ln}" stroke-width=".9"/>`;f+=`M${P(x-w*.4)} ${y+5}Q${P(x)} ${y+10} ${P(x+w*.4)} ${y+5}`;}});
  return s+`<path d="${f}" stroke="${fr}" stroke-width="1.7" stroke-linecap="round" fill="none"/>`;
}
const N_flake=["a..a..a.....",".a.a.a...b..","..aaa...bbb.","aaaaaaa.bbb.","..aaa...bbb.",".a.a.a...b..","a..a..a....."];
// Зимен венец: ела, шишарки и скреж
function artFir(){
  let s=`<defs>${grain(23)}${rgAt('fiA',.5,.28,.9,[0,'#fbfeff'],[.5,'#dbeaf2'],[1,'#a9c6d8'])}${rg('fiB',[0,'#fff',1],[1,'#fff',0])}${lg('fiC',[0,'#b57b48'],[1,'#6d4022'])}${lg('fiD',[0,'#1f5a68'],[1,'#0c2f42'])}${lg('fiE',[0,'#f4f9fc'],[1,'#a9bccb'])}${rg('fiF',[0,'#fff'],[.6,'#e4eef5'],[1,'#a9c0d0'])}</defs>
  <rect width="540" height="960" fill="url(#fiA)"/><circle cx="270" cy="262" r="230" fill="url(#fiB)"/>`;
  // ледени кристали
  const flake=(x,y,R,o,sw=1.4)=>{let d='';for(let k=0;k<6;k++){const a=k*60-90,q=(r,t)=>{const [u,v]=pol(x,y,r*R,a+t);return `${P(u)} ${P(v)}`;};d+=`M${x} ${y}L${q(1,0)}M${q(.62,0)}L${q(.86,17)}M${q(.62,0)}L${q(.86,-17)}M${q(.36,0)}L${q(.58,24)}M${q(.36,0)}L${q(.58,-24)}`;}return `<path d="${d}" stroke="#5f8fae" stroke-width="${sw}" stroke-opacity="${o}" stroke-linecap="round" fill="none"/>`;};
  s+=flake(62,128,28,.6)+flake(486,112,20,.5)+flake(502,340,24,.5)+flake(40,372,18,.45)+flake(470,446,13,.45)+flake(76,456,11,.4)+flake(30,226,11,.4)+flake(516,218,11,.4);
  const cx=270,cy=260,R=146;
  s+=`<g transform="translate(5 9)">${ringShade(cx,cy,R,'#2a5570',.08)}</g><circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="#174f43" stroke-width="20"/>`;
  const br=(L,w,k)=>needles(L,w,k?[['#14493f',3.2,1,0],['#23695a',2.6,.92,1.9],['#7fb5a6',1.3,.7,.9]]:[['#1a5548',3,1,0],['#368070',2.4,.9,1.8],['#cfe9ea',1.3,.72,.9]],'#5d4030',4.8);
  for(let i=0;i<18;i++){const a=i*20;s+=at(...pol(cx,cy,R-2,a),a+180+34,1,br(70,20,1));}
  for(let i=0;i<18;i++){const a=i*20+9;s+=at(...pol(cx,cy,R-4,a),a+180-24,1,br(60,18,0));}
  // шишарки
  const cn=(a,d,r,k)=>{const [x,y]=pol(cx,cy,R+d,a);return at(x,y,r,k,cone('url(#fiC)','#432613','#fff'));};
  s+=cn(90,-8,0,1.12)+cn(101,0,32,.95)+cn(79,0,-32,.95)+cn(-146,2,-20,.82)+cn(-134,6,18,.72)+cn(-28,0,20,.82)+cn(-40,6,-16,.7)+cn(8,-14,8,.62)+cn(172,-14,-8,.62);
  // сребърни топчета и скреж
  const bl=(a,d,r)=>{const [x,y]=pol(cx,cy,R+d,a);return `<circle cx="${P(x)}" cy="${P(y)}" r="${r}" fill="url(#fiF)" stroke="#8fa9bb" stroke-width=".8"/><circle cx="${P(x-r*.3)}" cy="${P(y-r*.35)}" r="${P(r*.24)}" fill="#fff"/>`;};
  s+=[[112,8,9],[68,8,9],[90,-16,8],[-118,4,8],[-152,8,7],[-16,10,7],[-52,4,8],[-88,0,9],[-78,8,6],[34,2,8],[146,2,8],[52,-8,6],[128,-8,6],[-168,-6,6],[-2,12,5]].map(q=>bl(...q)).join('');
  const r=rnd(19),A=[],B=[];for(let i=0;i<90;i++)(i%3?A:B).push(pol(cx,cy,R-26+r()*56,r()*360));s+=dots(A,2.4,'#fff',.95)+dots(B,3.8,'#fff',.95);
  const E=[],F=[];for(let i=0;i<44;i++)(i%2?E:F).push([r()*540,76+r()*400]);s+=dots(E,3,'#fff',.9)+dots(F,5,'#fff',.75);
  s+=initialSlot({x:270,y:294,size:152,fill:'url(#fiD)'})+dateSlot({x:270,y:333,size:10.5,spacing:3.4,fill:'#1f4f62'});
  s+=sparkle(158,150,11,'#fff',.95)+sparkle(396,186,10,'#fff',.95)+sparkle(360,392,10,'#fff',.9)+sparkle(146,336,9,'#fff',.9);
  return slim(s)+grainRect(23,.1)+ribbon(N_flake,{a:'#1f5a68',b:'#b0683a'});
}
card({
  id: 'w_fir', art: artFir, top: 500,
  colors: { ink: '#1f3f50', title: '#12384c', accent: '#8a4a22', muted: '#3a5a6b', line: 'rgba(18,56,76,.26)', head: '#1a4a5e', seal: '#12384c', panel: 'rgba(255,255,255,.55)', leaf: '#dcecf4' },
  demo: { h: 'Честит имен ден!', to: 'За Никола и Елка', w: 'Нека в студените дни домът ви е топъл, трапезата — пълна, а приятелите — наблизо!', l: 'Зимните именни дни събират хората край огъня. Елата остава зелена и през най-големия студ — знак за живот и устойчивост.' },
});
})();
