import { MessageBuilder } from "../shared/message-side";
const messageBuilder = new MessageBuilder();
async function postLocal(params) {
  try {
    const res = await Promise.race([
      fetch({
        url: "http://127.0.0.1:8765/save",
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(params)
      }),
      new Promise((_, reject) => setTimeout(() => reject(new Error("timeout")), 5000))
    ]);
    return res && res.status >= 200 && res.status < 300;
  } catch (e) {
    return false;
  }
}
AppSideService({
  onInit() {
    messageBuilder.listen(() => {});
    messageBuilder.on("request", async (ctx) => {
      const jsonRpc = messageBuilder.buf2Json(ctx.request.payload);
      if (jsonRpc.method === "SAVE_LOCATION") {
        settings.settingsStorage.setItem("location", JSON.stringify(jsonRpc.params));
        const local = await postLocal(jsonRpc.params);
        ctx.response({ data: { result: "OK", local: local } });
      }
    });
  },
  onRun() {},
  onDestroy() {}
});
