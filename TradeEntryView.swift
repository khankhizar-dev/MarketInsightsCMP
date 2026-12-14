// xcode: set sdk=iOS

import SwiftUI
import Shared

/// Native SwiftUI alternative that reuses the shared KMP business rule.
struct TradeEntryView: View {
    @State private var symbol = "ACME"
    @State private var quantity = "10"
    @State private var limitPrice = "182.40"
    @State private var validationMessage = ""
    private let validator = TradeValidatorBridge()

    var body: some View {
        Form {
            TextField("Symbol", text: $symbol)
            TextField("Quantity", text: $quantity).keyboardType(.numberPad)
            TextField("Limit price", text: $limitPrice).keyboardType(.decimalPad)

            Button("Validate order") {
                let parsedQuantity = Int64(quantity) ?? 0
                let parsedPrice = Double(limitPrice) ?? 0
                if let message = validator.validateMessage(
                    symbol: symbol,
                    quantity: parsedQuantity,
                    limitPrice: parsedPrice
                ) {
                    validationMessage = message
                } else {
                    validationMessage = "Client checks passed. Server validation is still required."
                }
            }
            Text(validationMessage)
        }
        .navigationTitle("Trade ticket")
    }
}
