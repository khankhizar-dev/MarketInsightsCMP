import SwiftUI
import UIKit
import Shared

struct ContentView: View {
    var body: some View {
        // Primary CMP route: ComposeUIViewController is exported by the generated Shared framework.
        ComposeViewController()
            .ignoresSafeArea()
    }
}

private func ComposeViewController() -> UIViewController {
    MainViewControllerKt.MainViewController()
}
