<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Your sales</title>
    <link rel="stylesheet" type="text/css" href="/css/style.css"/>
</head>
<body>
<div class="menuLine">
    <input type="button" class="menuButton" value="All sales" onclick="location.href='/pbh-visual/getAll'">
    <input type="button" class="menuButton" value="Beat sales" onclick="location.href='/pbh-visual/beat'">
</div>
<hr>

<h2>Your sales</h2>
<p>You can turn on auto-sellers for your skins here</p>

<#if inventory?size==0>
    <p>Your inventory is empty :(</p>
    <#else>
        <article>
    <#list inventory?sort_by("balance")?sort_by("price")?reverse as stackable>
        <div class="beatPair">

            <h3>${stackable.metadata.champion} - ${stackable.metadata.name}</h3>
            <p>Balance: ${stackable.balance}</p>

            <table>
                <#if stackable.price != 0>
                    <tr>
                        <th>Your price: </th>
                        <td>${stackable.price}</td>
                    </tr>
                <#else>
                    <tr>
                        <th>At the market: </th>
                        <td>${stackable.marketPrice}</td>
                    </tr>
                </#if>

                <tr>
                    <th>Average: </th>
                    <td>${stackable.averagePrice}</td>
                </tr>
            </table>

            <#if stackable.seller?has_content>
                <#if stackable.sale_id?has_content>
                    <p>Auto-seller is on</p>
                <#else>
                    <p>Auto-seller is waiting</p>
                </#if>
                <p>${stackable.seller.priceMin} - ${stackable.seller.priceMax}</p>
                <p><input type="button" value="Cancel auto-seller"
                          onclick="location.href='/pbh/auto-sell-cancel/${stackable._id}'"></p>
            <#else>
                <p>
                <form action="/pbh/auto-sell" method="post">
                    <input type="hidden" name="skinId" value="${stackable._id}">
                    <table>
                        <tr>
                            <th>From:</th><th>To:</th>

                        </tr>
                        <tr>
                            <td><input name="priceMin" type="number" placeholder="Min" value="${(stackable.averagePrice)?c}"></td>
                            <td><input name="priceMax" type="number" placeholder="Max" value="${(stackable.averagePrice*1.5)?int?c}"></td>
                        </tr>

                    </table>
                    <table>

                        <#if stackable.sale_id?has_content>
                            <tr>
                                <td><input type="submit" value="Add auto-seller"></td>
                            </tr>
                            <tr>
                                <td><input type="button" value="Cancel" onclick="location.href='/pbh/cancel/${stackable.sale_id}'"></td>
                            </tr>
                        <#else>
                            <tr>
                                <td><input type="submit" value="Sell"></td>
                            </tr>
                        </#if>
                    </table>
                </form>
                </p>
            </#if>

        </div>
        <br>
    </#list>
        </article>
</#if>



</body>
</html>