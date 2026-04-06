<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Beat sales</title>
    <link rel="stylesheet" type="text/css" href="/css/style.css"/>
</head>
<body>
<div class="menuLine">
    <input type="button" class="menuButton" value="All sales" onclick="location.href='/pbh-visual/getAll'">
    <input type="button" class="menuButton" value="My sales" onclick="location.href='/pbh-visual/my-sales'">
</div>
<hr>

<h2>Your sales, which are beat:</h2>

<#if beatList?size == 0><p>No one dares beat your sales.</p><#else>

<article>
    <#list beatList as beatPair>

        <div class="beatPair">
            <h3>${beatPair.first.metadata.champion} - ${beatPair.first.metadata.name}</h3>
            <table>
                <tr>
                    <th>Your price: </th>
                    <td>${beatPair.first.price}</td>
                </tr>
                <tr>
                    <th>Competitor's price: </th>
                    <td>${beatPair.second.price}</td>
                </tr>
            </table>
            <p>
            <input type="button" value="Beat this sale"
                   onclick="location.href='${"/pbh/beat/"
                   + beatPair.first.sale_id + "/"
                   + beatPair.first._id + "/"
                   + (beatPair.second.price?int - 1)?c}'">
            <br><br>
            <input type="button" value="Cancel my sale" onclick="location.href='/pbh/cancel/${beatPair.first.sale_id}'">
            <br><br>
            <input type="button" value="Buy competitor's skin"
                   onclick="location.href='/pbh/buy/${beatPair.second.sale_id}'">
            <br><br>
            <input type="button" value="Buy his and cancel mine"
                   onclick="location.href='/pbh/buy-cancel/${beatPair.second.sale_id + "/"
                   + beatPair.first.sale_id}'">
            </p>
        </div>
        <br>
    </#list>
</article>
</#if>

</body>
</html>