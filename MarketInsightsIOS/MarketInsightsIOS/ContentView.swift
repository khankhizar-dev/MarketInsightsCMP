
import SwiftUI
import UIKit
import Shared

struct ContentView: View {
    var body: some View {
        ComposeHost()
            .ignoresSafeArea()
    }
}

struct ComposeHost: UIViewControllerRepresentable {

    func makeUIViewController(
        context: Context
    ) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(
        _ uiViewController: UIViewController,
        context: Context
    ) {
        // Compose manages its own UI state.
    }
}
