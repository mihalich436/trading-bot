<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Transaction Result</title>
    <link rel="stylesheet" type="text/css" href="/css/style.css"/>
</head>
<body>

<h2>Received response:</h2>
<p><#if resultText?has_content>${resultText}</#if></p>
<input type="button" value="< Go back" onclick="location.href='/pbh-visual/beat'">

</body>
</html>