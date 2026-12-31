// Run with Blockbench 4.12.6 in the developer console: await divineStudio(0)
// Each return value contains the editable project and the exported Bedrock model.
async function divineStudio(k){
 const id=['luna','origin','abyss','chronos','eternity'][k];
 newProject(Formats.bedrock);
 Project.name=id;Project.model_identifier=id;Project.texture_width=256;Project.texture_height=256;Project.box_uv=true;
 const colors=[
 ['132959','3672ba','b4e8ff','ffca58','67ffff','fffadb'],
 ['153759','228e83','6fffc0','ffbf68','ff719d','fff5db'],
 ['180c23','461736','902243','df9849','ff273d','fff0b1'],
 ['142336','365071','915128','ffc468','5bf4ff','ffe1a3'],
 ['101335','3c287b','8a4bf3','ffc059','82ffff','fff7e4']][k];
 const canvas=document.createElement('canvas');canvas.width=canvas.height=256;
 const ctx=canvas.getContext('2d');
 for(let m=0;m<6;m++){
  const rgb=colors[m].match(/../g).map(c=>parseInt(c,16));
  for(let y=0;y<64;y++)for(let x=0;x<64;x++){
   let u=x%8,v=y%8;
   let l=.80+.18*(1-v/8)+.08*Math.sin((x+y)*.33);
   if((u==0||v==0)&&m<4)l*=.79;
   if((u==v||u+v==7)&&m>1)l+=.17;
   ctx.fillStyle='rgb('+rgb.map(c=>Math.min(255,Math.round(c*l))).join(',')+')';
   ctx.fillRect(64*(m%4)+x,64*Math.floor(m/4)+y,1,1);
  }
 }
 const png=canvas.toDataURL();
 let tx=new Texture({name:id+'.png'}).fromDataURL(png).add(false);
 await new Promise(r=>setTimeout(r,60));
 const channels={};let group;
 function bone(name,x,y,z,amp){
  group=new Group({name,origin:[x,24-y,z]}).init();
  channels[name]={rotation:{'0.0':[0,0,-amp],'1.0':[0,0,amp],'2.0':[0,0,-amp]}};
 }
 function block(x,y,z,w,h,d,angle,m){
  let cube=new Cube({name:'inlay_'+m,from:[x-w/2,24-y-h/2,z-d/2],to:[x+w/2,24-y+h/2,z+d/2],
   origin:[x,24-y,z],rotation:[0,0,-angle],box_uv:true,uv_offset:[64*(m%4)+2,64*Math.floor(m/4)+2]}).addTo(group).init();
  cube.applyTexture(tx,true);
 }
 function feather(x,y,z,r,w,h,m){
  let a=r*Math.PI/180;
  for(let j=0;j<4;j++){
   let t=h*(j+.5)/4;
   block(x+Math.sin(a)*t,y-Math.cos(a)*t,z-j*.12,w*(1-j*.28),h*.27,Math.max(.32,w*.32),r,j==3&&m==0?2:m);
  }
  block(x+Math.sin(a)*h*.34,y-Math.cos(a)*h*.34,z-w*.22,.32,h*.65,.3,r,3);
 }
 function wheel(x,y,z,r,n,m){
  for(let i=0;i<n;i++){
   let a=2*Math.PI*i/n;
   block(x+r*Math.sin(a),y-r*Math.cos(a),z,2*r*Math.tan(Math.PI/n),.65,.7,360*i/n,m);
  }
 }
 for(let s of [-1,1]){
  let side=s<0?'west':'east';
  if(k===0){
   bone('aurora_'+side,s*4,3,2,s*5);
   for(let i=0;i<8;i++)feather(s*(5+i*.38),4+i*.82,3+i*.1,s*(53+i*11),2.4,14-i*.85,i%2?1:2);
   bone('velvet_'+side,s*3,-6,-7,s*1.5);
   for(let i=0;i<4;i++)feather(s*(4+i*2.6),-7-i*1.5,-8.6,s*(12+i*6),1.12,6+i,3);
   for(let j=0;j<5;j++)block(s*(4+j*.8),-6+j*1.1,-10,.6,.6,.6,45,4);
   feather(s*3,0,-9,s*166,1.82,9,2);
  }else if(k===1){
   bone('ribbon_'+side,s*4,-7,1,s*6);
   for(let j=0;j<5;j++)feather(s*(4+j*.63),-6+j*.64,1+j*.32,s*(158-j*7),2.15,19+j*.9,j%2?1:2);
   bone('orchid_'+side,s*3,4,7,s*4);
   for(let j=0;j<6;j++)feather(s*5,5+j,7+j*.2,s*(31+j*15),4.6,22-j*.7,j%2?4:5);
   bone('veil_'+side,s*2,8,-5,s*2);
   for(let i=0;i<4;i++)feather(s*(1.7+i),9,-4.9,s*(168-i*12),1.4,11-i*.86,i%2?3:4);
   block(s*2,-5.5,-4,1.7,.42,.45,-s*13,0);
   block(s*1.55,-5,-4,.52,.76,.42,0,2);
  }else if(k===2){
   bone('pinion_'+side,s*5,3,9,s*7);
   for(let j=0;j<7;j++)feather(s*(12+j*.86),-9+j*.48,5+j*.22,s*(86+j*14),3.7,14+j*.91,j%2?0:2);
   bone('jaw_'+side,s*4,-4,-8,s*3);
   for(let j=0;j<6;j++){
    feather(s*4,-5+j*1.24,-8,s*(24+j*17),1.57,8-j*.3,j%2?1:3);
    block(s*(2.1+j*.27),-6+j*.26,-10.4,.7,.66,.46,35,4);
   }
   feather(s*3.6,-2,-14.3,s*177,1,4.4,5);
   for(let j=0;j<4;j++)block(s*(5+j*2),6+j,-5,2,1.04,1,-s*33,3);
  }else if(k===3){
   bone('escapement_'+side,s*8,1,-5,s*24);
   let x=s*8;
   wheel(x,1,-5.25,3.33,16,3);
   for(let j=0;j<8;j++){
    let a=j*Math.PI/4;block(x+4*Math.cos(a),1+4*Math.sin(a),-5,1.41,1.65,1.36,j*45,2);
    block(x+1.62*Math.cos(a),1+1.62*Math.sin(a),-5.3,2.89,.34,.51,j*45,3);
   }
   block(x,1,-6,1.36,1.36,1,45,4);
   bone('piston_'+side,x,6,5,s*2);
   for(let j=0;j<4;j++)block(s*(4+j*1.4),12+j*.5,4,1,9-j*.87,1.33,s*15,j%2?2:3);
   for(let j=0;j<4;j++)block(s*6,15+j*1.5,-2,3.9,1,1.3,0,j%2?1:3);
  }else{
   bone('eclipse_'+side,s*3,0,8,s*4);
   for(let j=0;j<8;j++)feather(s*4,1+j*.44,8+j*.14,s*(19+j*18),3.1,18-j%3*3,j%3==0?2:0);
   bone('diadem_'+side,s*2,-6,-3,s*1.5);
   for(let i=0;i<4;i++)feather(s*(2+i),-6,-3,s*(12+11*i),1.37,9-i*.77,i%2?3:5);
   for(let i=0;i<5;i++)block(s*(2+i*.76),6+i*1.5,-3.5,1.38,2.44,.64,-s*42,i%2?2:3);
  }
 }
 bone('seal',0,0,0,0);
 if(k===0){wheel(0,4,-11.2,2,12,3);block(0,4,-11.7,1.5,1.5,.48,45,4);}
 if(k===1){for(let j=0;j<5;j++)block(0,3+j*1.22,-3.5,.78,.78,.5,45,3);}
 if(k===2){for(let j=0;j<4;j++)block(0,-8+j*1.23,-10.57,1.18,1.18,.56,45,j%2?3:4);}
 if(k===3){wheel(0,-6,-6,6,24,2);for(let j=0;j<3;j++)feather(-2+j*2,-11,-2,(j-1)*20,1.4,5-j%2,3);}
 if(k===4){wheel(0,5,-5.7,3,16,3);block(0,5,-6,2,2,.68,45,2);}
 const anim={format_version:'1.8.0',animations:{'animation.divine.pulse':{animation_length:2,loop:true,bones:channels}}};
 const geo=Codecs.bedrock.compile({raw:true});
 const project=Codecs.project.compile({raw:true});
 return {id,geo,anim,project,png,colors};
}
