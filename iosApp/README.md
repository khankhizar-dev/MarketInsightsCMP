# iOS target

`iosApp/` is the native Xcode host. The main app embeds the shared Compose UI through the generated `Shared` framework. `NativeInterop/TradeEntryView.swift` demonstrates the alternative: native SwiftUI calling the shared Kotlin `TradeValidator`.

Build the framework on macOS with Xcode installed. The exact generated Swift names can vary with Kotlin/Native export and framework configuration; verify the generated interface in Xcode and adjust the two bridge call sites if the compiler emits a module-qualified name differently. This repository intentionally keeps both CMP-hosted UI and native SwiftUI interop examples.

`Package.swift.template` shows the binary-target distribution shape for a generated `Shared.xcframework`; it is a template, not a build-ready package until that framework has been built and placed at the documented path.
