import SwiftUI
import Shared

/// Alternative native SwiftUI integration using the same KMP domain validator.
struct TradeEntryView: View {
    @State private var symbol = "ACME"
    @State private var quantity = "10"
    @State private var limitPrice = "182.40"
    @State private var validationMessage = ""
    private let validator = TradeValidator(maxQuantity: 1_000_000)

    var body: some View {
        Form {
            TextField("Symbol", text: $symbol)
            TextField("Quantity", text: $quantity).keyboardType(.numberPad)
            TextField("Limit price", text: $limitPrice).keyboardType(.decimalPad)
            Button("Validate order") {
                let order = TradeOrder(symbol: symbol, quantity: Int64(quantity) ?? 0,
                                       limitPrice: Double(limitPrice) ?? 0, side: Side.buy)
                let result = validator.validate(order: order)
                if result is TradeValidationValid { validationMessage = "Client checks passed. Server validation still required." }
                else if let invalid = result as? TradeValidationInvalid { validationMessage = invalid.reason }
            }
            Text(validationMessage)
        }
        .navigationTitle("Trade ticket")
    }
}
