// Safari 27.2 passa NaN al posto di 0 e 1 quando una funzione JavaScript finisce chiamando il Wasm: la pagina resta bianca.
// Dentro un try la chiamata non è più l'ultima cosa, e l'errore non scatta. https://bugs.webkit.org/show_bug.cgi?id=329421
// Da togliere quando Skiko lo farà da solo, o quando Safari 27.2 non si userà più.
const wrapper = /^(export let \w+ = \(\.\.\.a\) => )(\(\w+ = loadedWasm\._\["\w+"\]\)\(\.\.\.a\))$/gm;

module.exports = function (source) {
    const fixed = source.replace(wrapper, "$1{ try { return $2 } catch (error) { throw error } }");
    if (fixed === source) throw new Error("Skiko è cambiato: controllare se skiko-safari.cjs serve ancora");
    return fixed;
};
