// Render the actual screen tree and transport with native device services replaced in Node.
const Module = require('node:module')
const fs = require('node:fs')
const ts = require('typescript')
const React = require('react')
const renderer = require('react-test-renderer')
const storage = new Map()
const native = new Proxy(
    {
        AppState: { currentState: 'active', addEventListener: () => ({ remove() {} }) },
        BackHandler: { addEventListener: () => ({ remove() {} }) },
        Linking: { addEventListener: () => ({ remove() {} }), getInitialURL: async () => null },
        Alert: { alert: (_title, _body, buttons) => buttons.at(-1).onPress() },
        Platform: { OS: 'android' },
        StyleSheet: { create: (x) => x, hairlineWidth: 1 },
    },
    { get: (obj, key) => (key in obj ? obj[key] : String(key)) }
)
const mocks = {
    'react-native-webview': { WebView: 'WebView' },
    'react-native': native,
    'react-native-safe-area-context': { SafeAreaProvider: 'SafeAreaProvider', SafeAreaView: 'SafeAreaView' },
    'react-native-svg': {
        __esModule: true,
        default: 'Svg',
        Line: 'Line',
        Rect: 'Rect',
        Polyline: 'Polyline',
        Text: 'SvgText',
    },
    'react-native-qrcode-svg': 'QRCode',
    'expo-secure-store': {
        getItemAsync: async (k) => storage.get(k) || null,
        setItemAsync: async (k, v) => {
            storage.set(k, v)
        },
        deleteItemAsync: async (k) => {
            storage.delete(k)
        },
    },
    'expo-document-picker': { getDocumentAsync: async () => ({ canceled: true }) },
    'expo-clipboard': {},
    'expo-crypto': { randomUUID: require('node:crypto').randomUUID },
}
const original = Module._load
Module._load = function (id, ...args) {
    return Object.hasOwn(mocks, id) ? mocks[id] : original.call(this, id, ...args)
}
function compile(mod, file) {
    const source = fs.readFileSync(file, 'utf8')
    const { outputText } = ts.transpileModule(source, {
        compilerOptions: {
            module: ts.ModuleKind.CommonJS,
            jsx: ts.JsxEmit.ReactJSX,
            esModuleInterop: true,
            target: ts.ScriptTarget.ES2022,
        },
    })
    mod._compile(outputText, file)
}
require.extensions['.tsx'] = compile
require.extensions['.ts'] = compile
global.IS_REACT_ACT_ENVIRONMENT = true
global.__DEV__ = true
global.WebSocket = class {
    close() {}
}
async function mount(component) {
    let view
    await renderer.act(async () => {
        view = renderer.create(component)
    })
    return view
}
function label(node) {
    return node
        .findAllByType('Text')
        .flatMap((n) => n.children.filter((x) => typeof x === 'string'))
        .join('')
}
async function press(view, title) {
    const n = view.root.findAllByType('Pressable').find((n) => label(n) === title)
    if (!n) throw Error('Missing button ' + title)
    if (n.props.disabled) throw Error('Disabled button ' + title)
    await renderer.act(async () => {
        await n.props.onPress()
    })
}
async function field(view, name, value) {
    const input = view.root.findAllByType('TextInput').find((n) => n.props.accessibilityLabel === name)
    if (!input) throw Error('Missing input ' + name)
    await renderer.act(async () => input.props.onChangeText(value))
}
module.exports = { React, renderer, mount, label, press, field, storage }
