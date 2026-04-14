package info.adamdziedzic.pillstack.infrastructure.adapter.email

object MagicLinkEmailTemplate {

    fun html(verifyUrl: String): String = """
        <!DOCTYPE html>
        <html lang="pl">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
        </head>
        <body style="margin: 0; padding: 0; background-color: #f4f4f5; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;">
            <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background-color: #f4f4f5; padding: 40px 0;">
                <tr>
                    <td align="center">
                        <table role="presentation" width="420" cellspacing="0" cellpadding="0" style="background-color: #ffffff; border-radius: 12px; overflow: hidden; box-shadow: 0 1px 3px rgba(0,0,0,0.1);">
                            <!-- Header -->
                            <tr>
                                <td style="background-color: #4f46e5; padding: 24px; text-align: center;">
                                    <span style="font-size: 24px; font-weight: 700; color: #ffffff; letter-spacing: -0.5px;">PillStack</span>
                                </td>
                            </tr>
                            <!-- Body -->
                            <tr>
                                <td style="padding: 32px 28px;">
                                    <p style="margin: 0 0 20px; font-size: 16px; color: #18181b; line-height: 1.5;">
                                        Cześć!
                                    </p>
                                    <p style="margin: 0 0 28px; font-size: 15px; color: #3f3f46; line-height: 1.6;">
                                        Aby się zalogować do aplikacji PillStack, kliknij poniższy przycisk:
                                    </p>
                                    <!-- CTA Button -->
                                    <table role="presentation" width="100%" cellspacing="0" cellpadding="0">
                                        <tr>
                                            <td align="center">
                                                <a href="$verifyUrl"
                                                   style="display: inline-block; background-color: #4f46e5; color: #ffffff; text-decoration: none; font-size: 15px; font-weight: 600; padding: 14px 32px; border-radius: 8px; letter-spacing: 0.3px;">
                                                    ZALOGUJ SIĘ
                                                </a>
                                            </td>
                                        </tr>
                                    </table>
                                    <p style="margin: 28px 0 0; font-size: 13px; color: #71717a; line-height: 1.5;">
                                        Lub wklej ten link w przeglądarce:<br>
                                        <a href="$verifyUrl" style="color: #4f46e5; word-break: break-all;">$verifyUrl</a>
                                    </p>
                                </td>
                            </tr>
                            <!-- Footer -->
                            <tr>
                                <td style="padding: 20px 28px; background-color: #fafafa; border-top: 1px solid #e4e4e7;">
                                    <p style="margin: 0; font-size: 12px; color: #a1a1aa; line-height: 1.5;">
                                        Link wygasa za 15 minut.<br>
                                        Jeśli nie prosiłeś o ten link, zignoruj tę wiadomość.
                                    </p>
                                </td>
                            </tr>
                        </table>
                    </td>
                </tr>
            </table>
        </body>
        </html>
    """.trimIndent()

    fun plainText(verifyUrl: String): String = """
        Cześć!
        
        Aby się zalogować do PillStack, kliknij link:
        $verifyUrl
        
        Link wygasa za 15 minut.
        Jeśli nie prosiłeś o ten link, zignoruj tę wiadomość.
    """.trimIndent()
}
