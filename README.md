# BrewUI
[![](https://jitpack.io/v/Eglijohn/brew-ui.svg)](https://jitpack.io/#Eglijohn/brew-ui)

A Java UI library using [Skija](https://github.com/HumbleUI/Skija).

### Built with BrewUI:
**Brew Mod** _(the reason BrewUI exists)_**:**
![Brew Mod](demo.png)

### Requirements
- Java 22+
- Skija `0.143.18` for your platform on the runtime classpath, e.g. `io.github.humbleui:skija-windows-x64:0.143.18`
  (also available as `skija-linux-x64`, `skija-macos-x64`, `skija-macos-arm64`, ...)

### Gradle
```gradle
repositories {
    maven { url "https://jitpack.io" }
}

dependencies {
    implementation "com.github.Eglijohn:brew-ui:${version}"
}
```
Replace `${version}` with the version in the JitPack badge at the top of the README.

## Input
`Keys` defines all the key, modifier, action and mouse-button constants BrewUI expects, which are the same as GLFW uses.
GLFW events can be passed straight in, events from other sources need to be translated first.

- Mouse click, move and scroll go to the root component: `root.handleClick`, `root.handleMove`, `root.handleScroll`,
  or `Component.dispatchClick`, `dispatchMove` and `dispatchScroll` if you use popups.
- Mouse release and drag, keys and typed characters are static: `Component.handleRelease`, `Component.handleDrag`,
  `Component.handleKey`, `Component.handleChar`.

## Backends
A `Backend` owns the Skija `DirectContext` and surface that BrewUI draws into. `GLBackend` is the built-in OpenGL implementation. 
Implement `Backend` yourself if you want to render into something other than GL.

## Themes
BrewUI can be themed, themes can be added and switched with `Themes.add` and `Themes.set`.  
By default, `DefaultTheme` is active.

## Fonts
You can register and switch fonts using `Fonts.register` and `Fonts.setDefault`.

## Drawing
Custom components draw through a `Painter`, which wraps the frame's Skija `Canvas`. Coordinates are local, `(0, 0)` is the component's top-left.

## Components
Everything on screen is a `Component`: a positioned, sized node in a tree, optionally with children, draw behavior and input hooks. Build a UI by instantiating components and wiring them with `add`; drive the tree each frame with `update(dt)` + `render(painter)`, and forward input as described under [Input](#input). Subclass `Component` and override `draw` + any `on*` hooks to make your own.

Built-ins can be found in `src/main/java/me/egli/brewui/component/components/`.

## License
[MIT](LICENSE.md)

> ## AI usage:
> AI has been used for some components, a bit of code and a part of the README.