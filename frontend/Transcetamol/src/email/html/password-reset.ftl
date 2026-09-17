<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>${msg("passwordResetSubject")}</title>
  <style>
    @import url("https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Manrope:wght@900&display=swap");

    body {
      margin: 0;
      padding: 32px 16px;
      background-color: #f7f5f0;
      font-family: 'Inter', Helvetica, Arial, sans-serif;
      -webkit-font-smoothing: antialiased;
    }
    .card {
      max-width: 512px;
      margin: 0 auto;
      background-color: #f7f5f0;
      border-radius: 16px;
      padding: 32px;
      box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
      border: 1px solid #E4E1DA;
    }
    .header {
      margin-bottom: 32px;
    }
    .brand-text {
      font-family: 'Manrope', Helvetica, Arial, sans-serif;
      font-size: 20px;
      font-weight: 900;
      color: #1a2421;
      vertical-align: middle;
      margin-left: 8px;
    }
    .title {
      font-family: 'Manrope', Helvetica, Arial, sans-serif;
      font-size: 24px;
      font-weight: 900;
      color: #1a2421;
      margin-top: 0;
      margin-bottom: 16px;
      line-height: 1.25;
    }
    .body-text {
      font-size: 16px;
      color: rgba(26, 36, 33, 0.8);
      line-height: 1.5;
      margin-top: 0;
      margin-bottom: 32px;
    }
    .button {
      display: inline-block;
      background-color: #4a988e;
      color: #ffffff !important;
      font-family: 'Inter', Helvetica, Arial, sans-serif;
      font-weight: 600;
      padding: 16px 32px;
      border-radius: 9999px;
      text-decoration: none;
      text-align: center;
    }
    .expiration {
      font-size: 14px;
      color: rgba(26, 36, 33, 0.6);
      margin-top: 32px;
      margin-bottom: 0;
    }
    .footer {
      margin-top: 32px;
      border-top: 1px solid #E4E1DA;
      padding-top: 24px;
      text-align: center;
    }
    .footer-text {
      font-size: 12px;
      color: rgba(26, 36, 33, 0.4);
      margin: 0;
    }
  </style>
</head>
<body>
  <div class="card">
    <div class="header">
      <img src="https://i.imgur.com/pCIh9LH.png" alt="Transcetamol Logo" height="50" style="vertical-align: middle;" referrerpolicy="no-referrer">
    </div>
    <h1 class="title">Reset your password</h1>
    <p class="body-text">Hello ${user.firstName!"there"}, we received a request to reset your password for your Transcetamol account. Please click the button below to choose a new password.</p>
    <a href="${link}" class="button" style="color: #ffffff;">Reset Password</a>
    <p class="expiration">This link will expire in ${linkExpirationFormatter(linkExpiration)}. If you didn't request a password reset, you can safely ignore this email.</p>
    <div class="footer">
      <p class="footer-text">&copy; ${.now?string("yyyy")} Transcetamol. All rights reserved.</p>
    </div>
  </div>
</body>
</html>
