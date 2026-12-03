package com.example.ui.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.local.ParticipantEntity
import com.example.domain.WellnessCalculator

object PassportPrinter {
  private var activeWebView: WebView? = null

  fun printOrSavePassport(context: Context, participant: ParticipantEntity) {
    val webView = WebView(context)
    activeWebView = webView

    val stars = WellnessCalculator.bmiIndicatorBar(participant.bmi)
    val html = buildPassportHtml(participant, stars)

    webView.webViewClient =
      object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = false

        override fun onPageFinished(view: WebView, url: String) {
          val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
          if (printManager != null) {
            val jobName = "SLSU_Wellness_Passport_${participant.passportId}"
            val printAdapter = webView.createPrintDocumentAdapter(jobName)
            printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
          }
          activeWebView = null
        }
      }

    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
  }

  private fun escapeHtml(text: String): String =
    text
      .replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
      .replace("'", "&#39;")

  private fun buildPassportHtml(p: ParticipantEntity, indicatorBar: String): String {
    val bmiFormatted = WellnessCalculator.formatBmi(p.bmi)
    val weightFormatted = WellnessCalculator.formatMeasure(p.weightKg)
    val heightFormatted = WellnessCalculator.formatMeasure(p.heightCm)
    return """
      <!DOCTYPE html>
      <html>
      <head>
        <meta charset="UTF-8" />
        <style>
          body { font-family: Arial, sans-serif; background: #f3f7fb; padding: 24px; color: #0f223a; }
          .passport { max-width: 620px; margin: 0 auto; background: #ffffff; border: 2px solid #0a3d7a; border-radius: 16px; overflow: hidden; }
          .header { background: linear-gradient(135deg, #0a3d7a, #00acc1); color: #ffffff; padding: 20px 24px; }
          .header h1 { margin: 0; font-size: 20px; letter-spacing: 0.5px; }
          .header p { margin: 4px 0 0; font-size: 12px; opacity: 0.9; }
          .badge { display: inline-block; margin-top: 10px; background: rgba(255,255,255,0.2); padding: 4px 10px; border-radius: 999px; font-family: monospace; font-size: 13px; font-weight: bold; }
          .body { padding: 22px 24px; }
          .name { font-size: 22px; font-weight: 800; color: #0a3d7a; margin: 0 0 14px; letter-spacing: 0.6px; }
          .grid { width: 100%; border-collapse: collapse; margin-bottom: 16px; }
          .grid td { padding: 8px 10px; border-bottom: 1px solid #e2eaf3; font-size: 13px; }
          .label { color: #4b607a; font-weight: 600; width: 40%; }
          .val { font-weight: 700; color: #0f223a; }
          .meter-box { background: #f0f6fc; border: 1px solid #c8d6e5; border-radius: 10px; padding: 12px; margin-bottom: 14px; }
          .meter-title { font-size: 11px; font-weight: 700; color: #4b607a; text-transform: uppercase; margin-bottom: 6px; }
          .meter { font-family: monospace; font-size: 13px; color: #0a3d7a; word-break: break-all; }
          .advice { background: #e0f7fa; border-left: 4px solid #00acc1; padding: 10px 12px; border-radius: 6px; font-size: 13px; margin-bottom: 14px; }
          .generated { color: #16a34a; font-weight: 800; font-size: 13px; text-align: center; padding: 10px; background: #dcfce7; border-radius: 8px; }
        </style>
      </head>
      <body>
        <div class="passport">
          <div class="header">
            <h1>SLSU STUDENT WELLNESS PASSPORT</h1>
            <p>SLSU Student Wellness Management System</p>
            <div class="badge">Passport ID: ${escapeHtml(p.passportId)}</div>
          </div>
          <div class="body">
            <div class="name">${escapeHtml(p.fullName.uppercase())}</div>
            <table class="grid">
              <tr><td class="label">Age / Group</td><td class="val">${p.age} yrs (${escapeHtml(p.ageGroup)})</td></tr>
              <tr><td class="label">Sex</td><td class="val">${escapeHtml(p.sex)}</td></tr>
              <tr><td class="label">Measurements</td><td class="val">$weightFormatted kg | $heightFormatted cm</td></tr>
              <tr><td class="label">BMI Score</td><td class="val">$bmiFormatted</td></tr>
              <tr><td class="label">Assessment Method</td><td class="val">${escapeHtml(p.assessmentMethod)}</td></tr>
              <tr><td class="label">Status</td><td class="val">${escapeHtml(p.statusText)}</td></tr>
              <tr><td class="label">Date Issued</td><td class="val">${escapeHtml(p.dateIssuedFormatted)}</td></tr>
            </table>
            <div class="meter-box">
              <div class="meter-title">BMI Indicator Bar (${WellnessCalculator.bmiIndicatorStarCount(p.bmi)} / 40)</div>
              <div class="meter">${escapeHtml(indicatorBar)}</div>
            </div>
            <div class="advice"><strong>Health Advice:</strong> ${escapeHtml(p.healthAdvice)}</div>
            <div class="generated">WELLNESS PASSPORT GENERATED!</div>
          </div>
        </div>
      </body>
      </html>
    """.trimIndent()
  }
}
