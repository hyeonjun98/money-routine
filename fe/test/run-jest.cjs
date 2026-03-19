process.env.TZ = "Asia/Seoul";

const { run } = require("jest");

run(process.argv.slice(2));
