(()=>{
const at=(x,y,r,k,inner)=>`<g transform="translate(${P(x)} ${P(y)})${r?` rotate(${P(r)})`:''}${k&&k!==1?` scale(${P(k)})`:''}">${inner}</g>`;
const pol=(cx,cy,R,a)=>[cx+R*Math.cos(a*D),cy+R*Math.sin(a*D)];
const rg=(id,...st)=>`<radialGradient id="${id}">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</radialGradient>`;
const rgAt=(id,cx,cy,r,...st)=>rg(id,...st).replace('<radialGradient',`<radialGradient cx="${cx}" cy="${cy}" r="${r}"`);
// по-лек запис: един знак след запетаята и общ заоблен край на линиите
const slim=s=>{const n=(t,q)=>t.replace(/-?\d*\.\d+/g,v=>String(Math.round(v*q)/q).replace(/^(-?)0\./,'$1.'));return '<g stroke-linecap="round">'+s.replace(/ stroke-linecap="round"/g,'').replace(/ d="([^"]*)"/g,(m,d)=>` d="${n(d,10).replace(/ +(?=[-A-Za-z])/g,'').replace(/([A-Za-z]) +/g,'$1')}"`).replace(/translate\([^)]*\)/g,m=>n(m,10))+'</g>';};
// лентите горе и долу: всеки ред клетки е къса дебела черта — много по-кратък път от квадратчета
const ribbon=(m,c1,c2,cell=3)=>[[10,c1],[950-m.length*cell,c2||c1]].map(([y,c])=>{const o={};m.forEach((row,j)=>{const w=row.length;for(let i=0,N=540/cell;i<N;){const ch=row[i%w];let k=i;while(k<N&&row[k%w]===ch)k++;if(ch!=='.')(o[ch]=o[ch]||[]).push(`M${i*cell} ${y+(j+.5)*cell}h${(k-i)*cell}`);i=k;}});return Object.entries(o).map(([k,v])=>`<path d="${v.join('')}" stroke="${c[k]}" stroke-width="${cell}" fill="none"/>`).join('');}).join('');
const N_chain=["...a......","..aba...c.",".abbba.ccc","abbcbba.c.",".abbba.ccc","..aba...c.","...a......"];
// Празник от сайта на читалището: яворов лист, извезан с шевица върху тъмен сукман
function artSite(){
  let s=`<defs>${grain(19)}${rgAt('siA',.5,.28,.85,[0,'#4a3a34'],[.45,'#2a201f'],[1,'#120d0e'])}${rg('siB',[0,'#ffcf7a',.34],[1,'#ffcf7a',0])}</defs>
  <rect width="540" height="960" fill="url(#siA)"/><circle cx="270" cy="250" r="260" fill="url(#siB)"/>`;
  // яворов лист по клетки: дясната половина на контура (1 единица = 1 бод), огледално наляво
  const H=[[0,-1],[3,8],[8,11],[7,17],[12,20],[11,30],[17,25],[19,16],[24,19],[32,13],[31,20],[39,21],[35,28],[37,33],[29,38],[25,44],[33,43],[39,39],[41,44],[50,46],[45,50],[46,55],[38,56],[34,61],[25,60],[14,63],[6,67],[0,71]];
  const pts=H.concat(H.slice(1,-1).reverse().map(([x,y])=>[-x,y])),n=pts.length;
  const inside=(x,y)=>{let k=false;for(let i=0,j=n-1;i<n;j=i++){const [a,b]=pts[i],[p,q]=pts[j];if((b>y)!==(q>y)&&x<(p-a)*(y-b)/(q-b)+a)k=!k;}return k;};
  const c=4.7,W=50,T=72,x0=P(270-(W+.5)*c),y0=76,cell=[];
  for(let j=0;j<T;j++){cell.push([]);for(let i=-W;i<=W;i++)cell[j].push(inside(i+.01,j+.5)&&inside(-i+.01,j+.5)?99:0);}
  const at2=(i,j)=>(cell[j]&&cell[j][i])||0;
  for(let k=0;k<12;k++)for(let j=0;j<T;j++)for(let i=0;i<=2*W;i++)if(cell[j][i])cell[j][i]=Math.min(cell[j][i],1+Math.min(at2(i-1,j),at2(i+1,j),at2(i,j-1),at2(i,j+1)));
  // шевицата: контури, жилки като клонки, голяма розета в сърцето на листа
  const V=new Map(),vein=(x1,y1,x2,y2,tw)=>{const m=Math.max(Math.abs(x2-x1),Math.abs(y2-y1));for(let k=0;k<=m;k++){const x=Math.round(x1+(x2-x1)*k/m),y=Math.round(y1+(y2-y1)*k/m);V.set(x+','+y,'e');if(tw&&k>8&&k%5===0&&k<m-3)for(let q=1;q<=3;q++)for(const e of [-1,1]){const dx=x2===x1?e*q:Math.sign(x2-x1)*(e>0?q:0),dy=x2===x1?-q:(e>0?0:-q);V.set((x+dx)+','+(y+dy),q===3?'r':'e');}}};
  vein(0,71,0,4,1);[1,-1].forEach(e=>{vein(0,47,e*31,16,1);vein(0,47,e*44,49,1);});
  const rose8=(x,y)=>{const a=Math.abs(x),b=Math.abs(y-47),m=Math.max(a,b),d=a+b;if(d<=1)return 'w';if(d<=3)return 'g';if(a===b&&m<=6)return 'd';if(m<=7&&(Math.abs(a-b)<=2||d<=8)&&d<=11)return 'r';if(m<=8&&d<=12)return 'w';if(d<=13&&m<=9)return 'g';return null;};
  const C={};for(let j=0;j<T;j++)for(let i=0;i<=2*W;i++){const d=cell[j][i];if(!d)continue;const x=i-W;let k;
    if(d===1)k='g';else if(d<=2)k='d';else k=rose8(x,j)||V.get(x+','+j)||(d<=4?'r':d===5?'w':d===6&&(x+j)%2===0?'g':(Math.abs(x)+j)%6===0&&(Math.abs(x)-j+600)%6===0?'g':'w');(C[k]=C[k]||[]).push([i,j]);}
  const col={g:'#f3c354',d:'#7f1420',r:'#cf2f38',e:'#2f8a57',w:'#fbf1dc'};
  const px=v=>P(v);
  s+=`<path d="${pts.map(([x,y],i)=>(i?'L':'M')+P(270+x*c+6)+' '+P(y0+y*c+9)).join('')}Z" fill="#000" opacity=".3"/>`;
  for(const k in C){let d='';const R={};C[k].forEach(([i,j])=>(R[j]=R[j]||[]).push(i));for(const j in R){const a=R[j];let st=a[0],pr=a[0];for(let q=1;q<=a.length;q++){if(a[q]===pr+1){pr=a[q];continue;}d+=`M${px(x0+st*c)} ${px(y0+(+j+.5)*c)}h${P((pr-st+1)*c)}`;st=pr=a[q];}}s+=`<path d="${d}" stroke="${col[k]}" stroke-width="${c+.1}" stroke-linecap="butt" fill="none"/>`;}
  // мрежата на бода
  let g='';for(let j=1;j<T;j++){let st=-1;for(let i=0;i<=2*W+1;i++){const v=at2(i,j);if(v&&st<0)st=i;if(!v&&st>=0){g+=`M${px(x0+st*c)} ${px(y0+j*c)}H${px(x0+i*c)}`;st=-1;}}}
  for(let i=0;i<=2*W;i++){let st=-1;for(let j=0;j<=T;j++){const v=at2(i,j);if(v&&st<0)st=j;if(!v&&st>=0){g+=`M${px(x0+i*c)} ${px(y0+st*c)}V${px(y0+j*c)}`;st=-1;}}}
  s+=`<path d="${g}" stroke="#2a1410" stroke-width=".9" stroke-opacity=".5" fill="none"/>`;
  // дръжката — златен конец
  s+=`<path d="M270 408C271 432 254 452 214 460" stroke="#7a5312" stroke-width="13" fill="none" stroke-linecap="round"/><path d="M270 408C271 432 254 452 214 460" stroke="#f0bd4e" stroke-width="9" fill="none" stroke-linecap="round"/><path d="M270 408C271 432 254 452 214 460" stroke="#a87820" stroke-width="9" stroke-linecap="butt" stroke-dasharray="2 6" fill="none"/>`;
  // тържествени искри
  const r=rnd(8),co=['#f0bd4e','#d8323a','#3f9a62','#fbf1dc'];for(let i=0;i<46;i++){const [x,y]=pol(270,250,190+r()*110,r()*360);if(x>16&&x<524&&y>74&&y<470)s+=at(x,y,45,1,`<rect x="-2.5" y="-2.5" width="5" height="5" fill="${co[i%4]}" opacity="${P(.45+r()*.5)}"/>`);}
  s+=sparkle(66,132,10,'#ffe2a0',.9)+sparkle(478,140,9,'#ffe2a0',.85)+sparkle(452,392,8,'#ffe2a0',.7)+sparkle(92,376,7,'#ffe2a0',.7);
  return slim(s)+grainRect(19)+ribbon(N_chain,{a:'#f0bd4e',b:'#d8323a',c:'#fbf1dc'});
}
card({
  id: 'site', art: artSite, top: 488,
  colors: { ink: '#f5ecdc', title: '#fff6e0', accent: '#f0bd4e', muted: '#d9cbb8', line: 'rgba(240,189,78,.36)', head: '#f3d795', seal: '#f0bd4e', panel: 'rgba(255,255,255,.04)', leaf: '#2a201f' },
  demo: { h: 'Честит празник!', to: 'За приятелите на читалището', w: 'Нека този ден ви събере с близки и приятели — с песен, добра дума и повод за гордост!', l: 'Яворовият лист е в знака на нашето читалище, а шевицата пази ръцете и вкуса на бабите ни. С тях ви поздравяваме днес.' },
});
})();
