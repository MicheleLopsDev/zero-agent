// Corregge la pagina bianca di Safari 27.2: il motivo è in web/webpack/skiko-safari.cjs.
config.module.rules.push({
    test: /skiko\.mjs$/,
    loader: require("path").resolve(__dirname, "../../../../web/webpack/skiko-safari.cjs"),
});
