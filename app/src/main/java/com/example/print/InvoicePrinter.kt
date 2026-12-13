package com.example.print

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.core.AppLanguage
import com.example.core.StoreConstants
import com.example.core.formatDate
import com.example.core.formatDateTime
import com.example.core.formatInr
import com.example.data.local.KhataCustomerEntity
import com.example.data.local.KhataTransactionEntity
import com.example.data.local.OrderEntity
import com.example.data.local.OrderItemsCodec

object InvoicePrinter {

    fun printOrderInvoice(
        context: Context,
        order: OrderEntity,
        language: AppLanguage,
        isThermal80mm: Boolean
    ) {
        val html = buildOrderHtml(order, language, isThermal80mm)
        printHtml(context, "NUR_Invoice_${order.orderCode}", html)
    }

    fun printKhataStatement(
        context: Context,
        customer: KhataCustomerEntity,
        transactions: List<KhataTransactionEntity>,
        language: AppLanguage
    ) {
        val html = buildKhataHtml(customer, transactions, language)
        printHtml(context, "NUR_Khata_${customer.name.replace(" ", "_")}", html)
    }

    fun printFinancialSummary(
        context: Context,
        periodLabel: String,
        salesTotal: Long,
        otherIncomeTotal: Long,
        purchaseTotal: Long,
        expenseTotal: Long,
        netProfit: Long,
        language: AppLanguage
    ) {
        val isBn = language == AppLanguage.BENGALI
        val html = """
            <!DOCTYPE html>
            <html><head><meta charset="utf-8"><style>
                body { font-family: sans-serif; padding: 24px; color: #111; }
                .header { border-bottom: 2px solid #0B5D51; padding-bottom: 12px; margin-bottom: 16px; }
                .title { font-size: 22px; font-weight: bold; color: #0B5D51; }
                .sub { font-size: 12px; color: #555; }
                table { width: 100%; border-collapse: collapse; margin-top: 16px; }
                th, td { border: 1px solid #ddd; padding: 10px; text-align: left; }
                th { background: #EAF1EF; }
                .total { font-weight: bold; font-size: 16px; background: #F6F9F8; }
            </style></head><body>
            <div class="header">
                <div class="title">${StoreConstants.STORE_NAME} — ${StoreConstants.TAGLINE_EN}</div>
                <div class="sub">${StoreConstants.ADDRESS_EN}</div>
                <div class="sub">${if (isBn) "আর্থিক ও লাভ-ক্ষতি রিপোর্ট" else "Financial Profit & Loss Summary"} ($periodLabel) • ${formatDateTime(System.currentTimeMillis())}</div>
            </div>
            <table>
                <tr><th>${if (isBn) "বিবরণ" else "Particulars"}</th><th>${if (isBn) "পরিমাণ (₹)" else "Amount (₹)"}</th></tr>
                <tr><td>${if (isBn) "মোট বিক্রি" else "Total Sales"}</td><td>${formatInr(salesTotal)}</td></tr>
                <tr><td>${if (isBn) "অন্যান্য আয়" else "Other Income"}</td><td>${formatInr(otherIncomeTotal)}</td></tr>
                <tr><td>${if (isBn) "স্টক ক্রয়" else "Stock Purchases"}</td><td>${formatInr(purchaseTotal)}</td></tr>
                <tr><td>${if (isBn) "দোকানের খরচ" else "Shop Expenses"}</td><td>${formatInr(expenseTotal)}</td></tr>
                <tr class="total"><td>${if (isBn) "নিট লাভ / ক্ষতি" else "Net Profit / Loss"}</td><td>${formatInr(netProfit)}</td></tr>
            </table>
            </body></html>
        """.trimIndent()
        printHtml(context, "NUR_PnL_Summary", html)
    }

    fun buildOrderHtml(
        order: OrderEntity,
        language: AppLanguage,
        isThermal80mm: Boolean
    ): String {
        val isBn = language == AppLanguage.BENGALI
        val items = OrderItemsCodec.decode(order.itemsJson)
        val widthStyle = if (isThermal80mm) "max-width: 320px; margin: 0 auto; font-size: 12px;" else "padding: 24px; font-size: 14px;"
        val rows = items.joinToString("") { line ->
            val name = if (isBn && line.nameBn.isNotBlank()) line.nameBn else line.nameEn
            "<tr><td>$name</td><td style='text-align:center'>${line.qty}</td><td style='text-align:right'>${formatInr(line.unitPrice)}</td><td style='text-align:right'>${formatInr(line.lineTotal)}</td></tr>"
        }
        return """
            <!DOCTYPE html>
            <html><head><meta charset="utf-8"><style>
                body { font-family: sans-serif; color: #111; $widthStyle }
                .center { text-align: center; }
                .brand { font-size: 20px; font-weight: bold; color: #0B5D51; }
                .tagline { font-size: 12px; color: #D97706; font-weight: bold; }
                .addr { font-size: 11px; color: #555; margin-top: 4px; }
                .divider { border-top: 1px dashed #999; margin: 10px 0; }
                table { width: 100%; border-collapse: collapse; margin-top: 8px; }
                th, td { border-bottom: 1px solid #eee; padding: 6px 4px; text-align: left; }
                th { font-size: 11px; color: #555; }
                .badge { display: inline-block; padding: 3px 8px; background: #D1FAE5; color: #065F46; border-radius: 4px; font-weight: bold; font-size: 11px; }
            </style></head><body>
            <div class="center">
                <div class="brand">${StoreConstants.STORE_NAME}</div>
                <div class="tagline">${if (isBn) StoreConstants.TAGLINE_BN else StoreConstants.TAGLINE_EN}</div>
                <div class="addr">${StoreConstants.ADDRESS_EN}</div>
                <div class="addr">${StoreConstants.PHONE_DISPLAY}</div>
            </div>
            <div class="divider"></div>
            <div><b>${if (isBn) "ইনভয়েস নং" else "Invoice"}:</b> ${order.orderCode}</div>
            <div><b>${if (isBn) "তারিখ" else "Date"}:</b> ${formatDateTime(order.createdAt)}</div>
            <div><b>${if (isBn) "ক্রেতা" else "Customer"}:</b> ${order.customerName} (${order.customerPhone})</div>
            <div><b>${if (isBn) "ঠিকানা" else "Address"}:</b> ${order.deliveryAddress}</div>
            <div><b>${if (isBn) "পেমেন্ট" else "Payment"}:</b> ${order.paymentMethod}</div>
            <div class="divider"></div>
            <table>
                <tr>
                    <th>${if (isBn) "পণ্য" else "Item"}</th>
                    <th style="text-align:center">${if (isBn) "সংখ্যা" else "Qty"}</th>
                    <th style="text-align:right">${if (isBn) "দর" else "Rate"}</th>
                    <th style="text-align:right">${if (isBn) "মোট" else "Total"}</th>
                </tr>
                $rows
            </table>
            <div class="divider"></div>
            <div style="display:flex;justify-content:space-between;"><span>${if (isBn) "সাবটোটাল" else "Subtotal"}</span><span>${formatInr(order.subtotal)}</span></div>
            <div style="display:flex;justify-content:space-between;margin-top:4px;"><span>${if (isBn) "হোম ডেলিভারি" else "Home Delivery"}</span><span class="badge">${if (isBn) "ফ্রি ডেলিভারি (₹০)" else "FREE DELIVERY (₹0)"}</span></div>
            <div style="display:flex;justify-content:space-between;margin-top:8px;font-size:16px;font-weight:bold;"><span>${if (isBn) "সর্বমোট" else "Grand Total"}</span><span>${formatInr(order.totalAmount)}</span></div>
            <div class="divider"></div>
            <div class="center" style="font-size:11px;color:#555;">${if (isBn) "নূর স্টোরে কেনাকাটার জন্য ধন্যবাদ!" else "Thank you for shopping at NUR STORE!"}</div>
            </body></html>
        """.trimIndent()
    }

    private fun buildKhataHtml(
        customer: KhataCustomerEntity,
        transactions: List<KhataTransactionEntity>,
        language: AppLanguage
    ): String {
        val isBn = language == AppLanguage.BENGALI
        val rows = transactions.joinToString("") { tx ->
            "<tr><td>${formatDate(tx.timestamp)}</td><td>${tx.type}</td><td>${tx.note}</td><td style='text-align:right'>${formatInr(tx.amount)}</td><td style='text-align:right'>${formatInr(tx.balanceAfter)}</td></tr>"
        }
        return """
            <!DOCTYPE html>
            <html><head><meta charset="utf-8"><style>
                body { font-family: sans-serif; padding: 24px; color: #111; }
                .brand { font-size: 20px; font-weight: bold; color: #0B5D51; }
                table { width: 100%; border-collapse: collapse; margin-top: 12px; }
                th, td { border: 1px solid #ddd; padding: 8px; font-size: 12px; }
                th { background: #EAF1EF; text-align: left; }
            </style></head><body>
            <div class="brand">${StoreConstants.STORE_NAME} — ${if (isBn) "বাকি খাতা বিবরণী" else "Customer Khata Statement"}</div>
            <p>${StoreConstants.ADDRESS_EN}</p>
            <p><b>${customer.name}</b> (${customer.phone}) • ${customer.address}<br/>
            <b>${if (isBn) "বর্তমান বাকি" else "Current Due"}:</b> ${formatInr(customer.currentBalance)} | <b>${if (isBn) "ক্রেডিট লিমিট" else "Credit Limit"}:</b> ${formatInr(customer.creditLimit)}</p>
            <table>
                <tr><th>Date</th><th>Type</th><th>Note</th><th style="text-align:right">Amount</th><th style="text-align:right">Balance</th></tr>
                $rows
            </table>
            </body></html>
        """.trimIndent()
    }

    private fun printHtml(context: Context, jobName: String, html: String) {
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, adapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }
}
