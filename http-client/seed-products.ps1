param(
    [uri]$BaseUri = 'http://localhost:8080',
    [pscredential]$Credential
)

$ErrorActionPreference = 'Stop'
if (-not $BaseUri.IsLoopback) {
    throw 'Este script de dados de teste so pode ser executado contra uma API local.'
}

$baseUrl = $BaseUri.AbsoluteUri.TrimEnd('/')
$loginBody = if ($Credential) {
    @{ email = $Credential.UserName; senha = $Credential.GetNetworkCredential().Password }
} else {
    @{ email = 'admin@perfumaria.com'; senha = 'admin123' }
}
$session = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -ContentType 'application/json' -Body ($loginBody | ConvertTo-Json)
$headers = @{ Authorization = "Bearer $($session.accessToken)" }
$categories = Invoke-RestMethod -Uri "$baseUrl/categorias" -Headers $headers
if ($categories.Count -eq 0) { throw 'Cadastre ao menos uma categoria antes de carregar os produtos.' }

$existingNames = [System.Collections.Generic.HashSet[string]]::new()
$pageNumber = 0
do {
    $existingPage = Invoke-RestMethod -Uri "$baseUrl/produtos?page=$pageNumber&size=100&ordenacao=nome,asc" -Headers $headers
    foreach ($product in $existingPage.content) { [void]$existingNames.Add($product.nome) }
    $pageNumber++
} while ($pageNumber -lt $existingPage.totalPages)

$names = @(
    'Aurora', 'Brisa', 'Cedro', 'Dalia', 'Essencia', 'Flor de Lis',
    'Gardenia', 'Hibisco', 'Iris', 'Jasmim', 'Lavanda', 'Magnolia',
    'Neroli', 'Orquidea', 'Peonia', 'Rosa', 'Sandalwood', 'Tulipa',
    'Verbena', 'White Musk', 'Ylang', 'Zimbro', 'Ambar'
)
$brands = @('Peract Teste', 'Atelier Teste', 'Essencia Teste')
$created = 0
for ($index = 0; $index -lt $names.Count; $index++) {
    $name = 'Paginacao {0:D2} - {1}' -f ($index + 1), $names[$index]
    if ($existingNames.Contains($name)) { continue }

    $payload = @{
        nome = $name
        marca = $brands[$index % $brands.Count]
        fkCategoria = $categories[$index % $categories.Count].id
        precoCompra = 25 + (($index * 13) % 80)
        precoVenda = 120 + (($index * 17) % 150)
        volume = @(30, 50, 75, 100, 200)[$index % 5]
        medida = 'ML'
        genero = 'UNISSEX'
        estoqueAtual = $index
    }
    $savedProduct = Invoke-RestMethod -Uri "$baseUrl/produtos" -Method Post -Headers $headers -ContentType 'application/json' -Body ($payload | ConvertTo-Json)
    if (-not $savedProduct.id) { throw "API nao retornou ID para $name" }
    $created++
}

$testPage = Invoke-RestMethod -Uri "$baseUrl/produtos?nome=Paginacao%20&page=0&size=10&ordenacao=nome,asc" -Headers $headers
$allProducts = Invoke-RestMethod -Uri "$baseUrl/produtos?page=0&size=10&ordenacao=nome,asc" -Headers $headers
[pscustomobject]@{
    Criados = $created
    ProdutosDeTeste = $testPage.totalElements
    PaginasDeTeste = $testPage.totalPages
    TamanhoDaPagina = $testPage.size
    TotalNaApi = $allProducts.totalElements
}