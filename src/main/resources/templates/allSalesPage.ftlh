<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>All sales</title>
    <link rel="stylesheet" type="text/css" href="/css/style.css"/>
</head>
<body>

<input type="button" value="Beat sales" onclick="location.href='/pbh-visual/beat'">
<hr>

<h2>Available skins:</h2>

<article>
    <#list stackables as stackable>
        <div class="beatPair">
            <h3>${stackable.metadata.champion} - ${stackable.metadata.name}</h3>
            <p>
                <input type="button" value="Buy for ${stackable.price}"
                       onclick="location.href='/pbh/buy/${stackable.sale_id}'">
            </p>
        </div>
        <br>
    </#list>
</article>

</body>
</html>