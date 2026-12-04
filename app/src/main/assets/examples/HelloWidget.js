// HelloWidget — greeting, battery and a line from GitHub Zen. Tap Run to test,
// then add the "Scriptly" widget to your home screen and pick this script.
const w = new ListWidget();
w.backgroundColor = new Color("#1C1C1E");

const h = new Date().getHours();
const hello = w.addText(h < 12 ? "Good morning" : h < 18 ? "Good afternoon" : "Good evening");
hello.font = Font.boldSystemFont(18);

w.addSpacer(6);
const bat = w.addText("Battery " + Math.round(Device.batteryLevel() * 100) + "%" + (Device.isCharging() ? " ⚡" : ""));
bat.textColor = Color.blue();

w.addSpacer(); // flexible space

try {
  const zen = await new Request("https://api.github.com/zen").loadString();
  const t = w.addText(zen);
  t.textColor = Color.gray(); t.font = Font.caption1();
} catch (e) {
  w.addText("offline").textColor = Color.red();
}

console.log("widget built at " + new Date().toLocaleTimeString());
Script.setWidget(w);
