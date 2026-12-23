import { createWidget, widget, prop, align } from '@zos/ui'
import { Geolocation } from '@zos/sensor'
import { showToast } from '@zos/interaction'
import { setPageBrightTime, pauseDropWristScreenOff, pausePalmScreenOff, resetPageBrightTime } from '@zos/display'
import { home } from '@zos/router'
import { px } from '@zos/utils'
import { localStorage } from '@zos/storage'
const geo = new Geolocation()
const GREEN=0x1f8a70, DIM=0x8a8a8a
Page({
  state:{mode:'idle',timer:null},
  build(){
    this.state.text=createWidget(widget.TEXT,{x:px(27),y:px(70),w:px(400),h:px(200),text_size:px(34),align_h:align.CENTER_H,text:"Location",color:GREEN});
    this.state.button=createWidget(widget.BUTTON,{x:px(117),y:px(285),w:px(220),h:px(75),text_size:px(34),radius:px(38),normal_color:0x06231d,press_color:0x0a2e2a,text:"SCAN",click_func:()=>this.tap()});
    this.idle();
  },
  keep(sec){setPageBrightTime({brightTime:sec*1000});pauseDropWristScreenOff({duration:sec*1000});pausePalmScreenOff({duration:sec*1000});},
  clear(){if(this.state.timer){clearTimeout(this.state.timer);this.state.timer=null;}},
  idle(){this.clear();this.state.mode='idle';this.keep(40);this.state.timer=setTimeout(()=>home(),30000);},
  tap(){if(this.state.mode==='getting')this.stop();else this.save();},
  stop(){clearInterval(this.state.poll);geo.stop();this.state.text.setProperty(prop.TEXT,"Location");this.state.button.setProperty(prop.TEXT,"SCAN");this.idle();},
  save(){
    this.clear();this.state.mode='getting';this.keep(130);
    this.state.text.setProperty(prop.TEXT,"Getting...");
    this.state.button.setProperty(prop.TEXT,"STOP");
    
    let polls=0;const cb=()=>{
      if(this.state.mode!=='getting')return;
      polls++;if(polls<4)return;
      if(geo.getStatus()!=='A')return;
      this.state.mode='done';this.clear();clearInterval(this.state.poll);geo.stop();this.keep(40);
      let lat=geo.getLatitude({format:'DD'}),lng=geo.getLongitude({format:'DD'});
      const toDD=(v)=>{if(typeof v==='number')return v;const s=(v.direction==='S'||v.direction==='W')?-1:1;return s*(v.degrees+v.minutes/60+v.seconds/3600);};
      lat=toDD(lat);lng=toDD(lng);
      const time=Date.now();
      try{let list=localStorage.getItem('history',[]);if(typeof list==='string'){try{list=JSON.parse(list);}catch(e){list=[];}}list.unshift({lat,lng,time});localStorage.setItem('history',list.slice(0,5));}catch(e){}
      this.state.text.setProperty(prop.TEXT,lat.toFixed(6)+"\n"+lng.toFixed(6)+"\nSaved");
      this.state.button.setProperty(prop.TEXT,"SCAN");
      try{getApp()._options.globalData.messageBuilder.request({method:'SAVE_LOCATION',params:{lat,lng,time}}).then(()=>showToast({content:'Saved to phone'})).catch(()=>showToast({content:'Phone error'}));}catch(e){showToast({content:'Phone error'});}
      this.state.timer=setTimeout(()=>home(),30000);
    };
    geo.start();this.state.poll=setInterval(cb,5000);
    this.state.timer=setTimeout(()=>{
      if(this.state.mode!=='getting')return;
      this.state.mode='done';clearInterval(this.state.poll);geo.stop();this.keep(20);
      this.state.text.setProperty(prop.TEXT,"Timeout\nNo location");
      this.state.button.setProperty(prop.TEXT,"SCAN");
      
      this.state.timer=setTimeout(()=>home(),10000);
    },120000);
  },
  onDestroy(){this.clear();geo.stop();resetPageBrightTime();}
})
