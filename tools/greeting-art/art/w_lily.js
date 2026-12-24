(()=>{
const at=(x,y,r,k,inner)=>`<g transform="translate(${P(x)} ${P(y)})${r?` rotate(${P(r)})`:''}${k&&k!==1?` scale(${P(k)})`:''}">${inner}</g>`;
const pol=(cx,cy,R,a)=>[cx+R*Math.cos(a*D),cy+R*Math.sin(a*D)];
const rg=(id,...st)=>`<radialGradient id="${id}">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</radialGradient>`;
const rgAt=(id,cx,cy,r,...st)=>rg(id,...st).replace('<radialGradient',`<radialGradient cx="${cx}" cy="${cy}" r="${r}"`);
const lg=(id,...st)=>`<linearGradient id="${id}" x2="0" y2="1">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</linearGradient>`;
// по-лек запис: един знак след запетаята и общ заоблен край на линиите
const slim=s=>{const n=(t,q)=>t.replace(/-?\d*\.\d+/g,v=>String(Math.round(v*q)/q).replace(/^(-?)0\./,'$1.'));return '<g stroke-linecap="round">'+s.replace(/ stroke-linecap="round"/g,'').replace(/ d="([^"]*)"/g,(m,d)=>` d="${n(d,10).replace(/ +(?=[-A-Za-z])/g,'').replace(/([A-Za-z]) +/g,'$1')}"`).replace(/translate\([^)]*\)/g,m=>n(m,10))+'</g>';};
// лентите горе и долу: всеки ред клетки е къса дебела черта — много по-кратък път от квадратчета
const ribbon=(m,c1,c2,cell=3)=>[[10,c1],[950-m.length*cell,c2||c1]].map(([y,c])=>{const o={};m.forEach((row,j)=>{const w=row.length;for(let i=0,N=540/cell;i<N;){const ch=row[i%w];let k=i;while(k<N&&row[k%w]===ch)k++;if(ch!=='.')(o[ch]=o[ch]||[]).push(`M${i*cell} ${y+(j+.5)*cell}h${(k-i)*cell}`);i=k;}});return Object.entries(o).map(([k,v])=>`<path d="${v.join('')}" stroke="${c[k]}" stroke-width="${cell}" fill="none"/>`).join('');}).join('');
// лист с тъмна половина и жилка; сочи надясно
const leaf2=(l,w,a,b,v)=>`<path d="${leaf(l,w)}" fill="${a}"/><path d="M0 0C${P(l*.3)} ${w} ${P(l*.7)} ${w} ${l} 0Z" fill="${b}"/>${v?`<path d="M0 0H${P(l*.86)}" stroke="${v}" stroke-width=".9" fill="none"/>`:''}`;
// бял крем отпред, r≈46
function lily(g1,g2,ln){
  const p=(w,h)=>`M0 0C${-w*.7} ${-h*.18} ${-w*1.25} ${-h*.62} 0 ${-h}C${w*1.25} ${-h*.62} ${w*.7} ${-h*.18} 0 0Z`;
  let s='';for(const [w,g,o] of [[11,g2,60],[15,g1,0]])for(let k=0;k<3;k++){const L=w>12?47:45;s+=`<g transform="rotate(${o+k*120})"><path d="${p(w,L)}" fill="${g}" stroke="${ln}" stroke-width=".8"/><path d="M0-6V${-L*.84}" stroke="${ln}" stroke-width="1.6" stroke-opacity=".8"/><path d="M-3.4-10C-5-20-5-26-3-34M3.4-10C5-20 5-26 3-34" stroke="${ln}" stroke-width=".8" stroke-opacity=".6" fill="none"/></g>`;}
  let q='',an='';for(let k=0;k<6;k++){const [x,y]=pol(0,0,21,k*60+30+8);q+=`M0 0L${P(x)} ${P(y)}`;const [u,v]=pol(x,y,4.6,k*60+30+98),[m,n]=pol(x,y,-4.6,k*60+30+98);an+=`M${P(u)} ${P(v)}L${P(m)} ${P(n)}`;}
  return s+`<circle r="7" fill="#d9e39a" opacity=".85"/><path d="${q}" stroke="#e6efc0" stroke-width="1.7" stroke-linecap="round"/><path d="${an}" stroke="#e0962a" stroke-width="4" stroke-linecap="round"/><path d="M0 0L4-23" stroke="#b9cf86" stroke-width="2.4" stroke-linecap="round"/><circle cx="4" cy="-24" r="3" fill="#9dba62"/>`;
}
const lilyBud=(g,ln,gr)=>`<path d="M0 0V16" stroke="${gr}" stroke-width="2.6" stroke-linecap="round"/><path d="M0 2C-8-4-10-24 0-40C10-24 8-4 0 2Z" fill="${g}" stroke="${ln}" stroke-width=".8"/><path d="M0 0C-3-12-3-26 0-38M0 0C4-12 5-22 3-32" stroke="${ln}" stroke-width="1" fill="none"/><path d="M0 4C-6 1-7-4-7-8C-3-5 3-5 7-8C7-4 6 1 0 4Z" fill="${gr}"/>`;
const N_wave=["aa........aa",".aa..bb..aa.","..aa....aa..","b..aa..aa..b","b...aaaa...b","..c......c..",".ccc.cc.ccc.","..c......c.."];
// Бял крем — цветето от иконите на Благовещение; за светици и Богородични дни
function artLily(){
  let s=`<defs>${grain(28)}${rgAt('liA',.5,.28,.85,[0,'#3f6fa8'],[.45,'#1d3f78'],[1,'#0c1c42'])}${rg('liB',[0,'#dcebff',.45],[1,'#dcebff',0])}${lg('liC',[0,'#fffaf0'],[.6,'#f7e3ae'],[1,'#d9b45e'])}${rgAt('liD',.5,1,1,[0,'#dfe8b8'],[.4,'#fbfcf4'],[1,'#fff'])}${rgAt('liE',.5,1,1,[0,'#c5d3b4'],[.45,'#e6ece9'],[1,'#f6f9fb'])}${lg('liF',[0,'#f7e3ae'],[1,'#c99a3e'])}</defs>
  <rect width="540" height="960" fill="url(#liA)"/><circle cx="270" cy="252" r="240" fill="url(#liB)"/>`;
  const cx=270,cy=258,R=150;
  // златен обръч с тънки лъчи
  let ry='';for(let k=0;k<72;k++){const a=k*5,[x,y]=pol(cx,cy,R+16,a),[u,v]=pol(cx,cy,R+(k%2?26:36),a);ry+=`M${P(x)} ${P(y)}L${P(u)} ${P(v)}`;}
  s+=`<path d="${ry}" stroke="#f0d08a" stroke-width="1.5" stroke-opacity=".65" stroke-linecap="round"/><circle cx="${cx}" cy="${cy}" r="${R+9}" fill="none" stroke="#e6c069" stroke-width="1.6"/><circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="url(#liF)" stroke-width="6"/><circle cx="${cx}" cy="${cy}" r="${R-8}" fill="none" stroke="#e6c069" stroke-width="1.2" stroke-opacity=".8"/>`;
  // стъблата следват обръча от долу нагоре
  const st=(r,a0,a1,w,c)=>{let d='';for(let k=0;k<=30;k++){const t=k/30,a=a0+(a1-a0)*t,[x,y]=pol(cx,cy,r+Math.sin(t*9)*4,a);d+=(k?'L':'M')+P(x)+' '+P(y);}return `<path d="${d}" stroke="${c}" stroke-width="${w}" fill="none" stroke-linecap="round" stroke-linejoin="round"/>`;};
  s+=st(R+2,78,262,7,'#4a7a44')+st(R+1,78,262,2.4,'#9cc47c')+st(R+2,102,-22,6.5,'#4a7a44')+st(R+1,102,-22,2.2,'#9cc47c');
  const L=[['#7fb07a','#4d8258','#d9ecc4'],['#5f9a68','#386b4a','#bfdcb0'],['#a0c68e','#6b9a68','#eaf5d8']];
  const lf=(a,d,t,l,c)=>at(...pol(cx,cy,R+d,a),a+t,1,leaf2(l,7.5,...L[c]));
  for(let i=0;i<13;i++){const a=88+i*13;s+=lf(a,i%2?6:-4,90+(i%2?-34:38),54-i*1.2,i%3);if(i%3===0)s+=lf(a+5,6,90-52,42,(i+1)%3);}
  for(let i=0;i<9;i++){const a=92-i*13;s+=lf(a,i%2?6:-4,-90+(i%2?34:-38),52-i*1.4,(i+1)%3);}
  // пъпки по върховете
  const bd=(a,d,r,k)=>at(...pol(cx,cy,R+d,a),r,k,lilyBud('url(#liD)','#b9c39c','#5f9a58'));
  s+=bd(262,0,78,1.05)+bd(250,12,30,.95)+bd(244,-12,96,.85)+bd(-24,0,-10,1)+bd(-12,14,40,.88)+bd(-8,-12,-40,.8);
  // цветовете
  const FL=[[119,1.26,16,12],[85,1.04,12,40],[152,1.1,8,-10],[184,.98,2,26],[212,.86,0,4],[55,.92,8,18],[30,.8,0,50],[236,.66,2,30],[8,.62,2,8]];
  [...FL].reverse().forEach(([a,k,d,r])=>{const [x,y]=pol(cx,cy,R+d,a);s+=`<circle cx="${P(x+2)}" cy="${P(y+6)}" r="${P(38*k)}" fill="#081638" opacity=".22"/>`+at(x,y,r,k,lily('url(#liD)','url(#liE)','#aebb98'));});
  s+=initialSlot({x:270,y:288,size:152,fill:'url(#liC)'})+dateSlot({x:270,y:327,size:10.5,spacing:3.4,fill:'#f7e6bd'});
  s+=sparkle(64,132,9,'#f7e3ae',.85)+sparkle(478,120,9,'#f7e3ae',.85)+sparkle(488,408,7,'#f7e3ae',.7)+sparkle(400,142,6,'#fff',.8)+sparkle(40,300,5,'#fff',.6)+sparkle(506,270,5,'#fff',.6);
  return slim(s)+grainRect(28)+ribbon(N_wave,{a:'#e6c069',b:'#ffffff',c:'#9cc0ee'});
}
card({
  id: 'w_lily', art: artLily, top: 496,
  colors: { ink: '#eef3fb', title: '#fff8e6', accent: '#f0d08a', muted: '#cfdaee', line: 'rgba(240,208,138,.4)', head: '#f7e3ae', seal: '#f0d08a', panel: 'rgba(4,12,40,.22)', leaf: '#1d3f78' },
  demo: { h: 'Честит имен ден!', to: 'За Мария и Марияна', w: 'Нека светлината на този празник е с вас и с всички, които носите в сърцето си!', l: 'Белият крем е символ на чистота. В иконите на Благовещение архангел Гавраил го поднася на Богородица заедно с благата вест.' },
});
})();
