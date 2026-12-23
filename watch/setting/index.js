AppSettingsPage({
  build(props){
    let loc=null;
    try{loc=JSON.parse(props.settingsStorage.getItem("location"));}catch(e){}
    if(!loc)return View({style:{margin:"1em",fontSize:"1.5rem"}},["No saved location yet."]);
    const lat=Number(loc.lat).toFixed(6),lng=Number(loc.lng).toFixed(6);
    const url="https://www.google.com/maps?q="+lat+","+lng;
    return View({style:{margin:"1em",fontSize:"1.3rem",lineHeight:"2rem"}},[
      "Latitude: "+lat,
      View({},["Longitude: "+lng]),
      View({},[new Date(loc.time).toLocaleString()]),
      Button({label:"Open in Google Maps",style:{fontSize:"1.2rem",borderRadius:"30px",background:"#00b894",color:"white",marginTop:"1em",padding:"0.6em 1em"},onClick:()=>{try{location.href=url;}catch(e){}}}),
      TextInput({label:"Map URL",value:url}),
    ]);
  }
});
