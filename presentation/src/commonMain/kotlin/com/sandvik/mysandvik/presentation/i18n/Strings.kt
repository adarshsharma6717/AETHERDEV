package com.sandvik.mysandvik.presentation.i18n

import com.sandvik.mysandvik.domain.language.Language

/** Every UI string that is translated. Placeholders are written as {0}, {1}. */
enum class Str(vararg translations: String) {
    TabHome("Home", "Accueil", "Koti", "Главная", "Hjem", "Start", "Hem", "Início", "首页", "Strona główna"),
    TabShop("Shop", "Boutique", "Kauppa", "Магазин", "Butikk", "Shop", "Butik", "Loja", "商店", "Sklep"),
    TabFleet("My fleet", "Ma flotte", "Oma kalusto", "Мой парк", "Min flåte", "Meine Flotte", "Min flotta", "Minha frota", "我的设备", "Moja flota"),
    TabMore("More", "Plus", "Lisää", "Ещё", "Mer", "Mehr", "Mer", "Mais", "更多", "Więcej"),
    GoodMorning(
        "Good morning, {0}", "Bonjour, {0}", "Hyvää huomenta, {0}", "Доброе утро, {0}", "God morgen, {0}",
        "Guten Morgen, {0}", "God morgon, {0}", "Bom dia, {0}", "早上好，{0}", "Dzień dobry, {0}",
    ),
    OfflineSynced(
        "Offline data synced {0} min ago", "Données hors ligne synchronisées il y a {0} min",
        "Offline-tiedot synkronoitu {0} min sitten", "Офлайн-данные синхронизированы {0} мин назад",
        "Frakoblede data synkronisert for {0} min siden", "Offline-Daten vor {0} Min. synchronisiert",
        "Offlinedata synkades för {0} min sedan", "Dados offline sincronizados há {0} min",
        "离线数据已于 {0} 分钟前同步", "Dane offline zsynchronizowano {0} min temu",
    ),
    SearchPartsMachines(
        "Search parts, machines…", "Rechercher pièces, machines…", "Hae osia, koneita…", "Поиск деталей, машин…",
        "Søk etter deler, maskiner…", "Teile, Maschinen suchen…", "Sök delar, maskiner…",
        "Pesquisar peças, máquinas…", "搜索零件、设备…", "Szukaj części, maszyn…",
    ),
    ScanBarcode(
        "Scan barcode", "Scanner un code-barres", "Skannaa viivakoodi", "Сканировать штрихкод", "Skann strekkode",
        "Barcode scannen", "Skanna streckkod", "Ler código de barras", "扫描条形码", "Skanuj kod kreskowy",
    ),
    KitFinder(
        "Kit finder", "Recherche de kits", "Sarjahaku", "Подбор комплектов", "Settfinner",
        "Kit-Finder", "Kitsökare", "Localizador de kits", "套件查找", "Wyszukiwarka zestawów",
    ),
    Orders("Orders", "Commandes", "Tilaukset", "Заказы", "Bestillinger", "Bestellungen", "Beställningar", "Pedidos", "订单", "Zamówienia"),
    Manuals("Manuals", "Manuels", "Käyttöohjeet", "Руководства", "Manualer", "Handbücher", "Manualer", "Manuais", "手册", "Instrukcje"),
    FleetOverview(
        "Fleet overview", "Aperçu de la flotte", "Kaluston yleiskatsaus", "Обзор парка", "Flåteoversikt",
        "Flottenübersicht", "Flottöversikt", "Visão geral da frota", "设备概览", "Przegląd floty",
    ),
    ViewAll("View all", "Tout voir", "Näytä kaikki", "Показать все", "Vis alle", "Alle anzeigen", "Visa alla", "Ver tudo", "查看全部", "Zobacz wszystko"),
    Active("Active", "Actif", "Aktiivinen", "Активные", "Aktiv", "Aktiv", "Aktiv", "Ativo", "活跃", "Aktywne"),
    Inactive("Inactive", "Inactif", "Ei-aktiivinen", "Неактивные", "Inaktiv", "Inaktiv", "Inaktiv", "Inativo", "未激活", "Nieaktywne"),
    OnOrder("On order", "Commandé", "Tilattu", "В заказе", "Bestilt", "Bestellt", "Beställd", "Encomendado", "已订购", "Zamówione"),
    RecentOrders(
        "Recent orders", "Commandes récentes", "Viimeisimmät tilaukset", "Последние заказы", "Siste bestillinger",
        "Letzte Bestellungen", "Senaste beställningar", "Pedidos recentes", "最近订单", "Ostatnie zamówienia",
    ),
    SeeAll("See all", "Tout voir", "Näytä kaikki", "Все", "Se alle", "Alle ansehen", "Se alla", "Ver tudo", "查看全部", "Zobacz wszystko"),
    Shipped("Shipped", "Expédié", "Lähetetty", "Отправлен", "Sendt", "Versendet", "Skickad", "Enviado", "已发货", "Wysłano"),
    Pending("Pending", "En attente", "Odottaa", "В ожидании", "Venter", "Ausstehend", "Väntar", "Pendente", "待处理", "Oczekuje"),
    Promotion("PROMOTION", "PROMOTION", "KAMPANJA", "АКЦИЯ", "TILBUD", "AKTION", "ERBJUDANDE", "PROMOÇÃO", "促销", "PROMOCJA"),
    LanguageTitle("Language", "Langue", "Kieli", "Язык", "Språk", "Sprache", "Språk", "Idioma", "语言", "Język"),
    LanguageNote(
        "More languages are coming soon. The app follows your device language by default.",
        "D'autres langues arrivent bientôt. L'application suit par défaut la langue de votre appareil.",
        "Lisää kieliä tulossa pian. Sovellus käyttää oletuksena laitteesi kieltä.",
        "Скоро появятся новые языки. По умолчанию приложение использует язык устройства.",
        "Flere språk kommer snart. Appen følger enhetens språk som standard.",
        "Weitere Sprachen folgen in Kürze. Standardmäßig verwendet die App die Sprache Ihres Geräts.",
        "Fler språk kommer snart. Appen följer enhetens språk som standard.",
        "Mais idiomas em breve. Por padrão, a app segue o idioma do seu dispositivo.",
        "更多语言即将推出。应用默认跟随设备语言。",
        "Wkrótce więcej języków. Domyślnie aplikacja używa języka urządzenia.",
    ),
    SwitchAccount(
        "Switch account", "Changer de compte", "Vaihda tiliä", "Сменить аккаунт", "Bytt konto",
        "Konto wechseln", "Byt konto", "Mudar de conta", "切换账户", "Zmień konto",
    ),
    SearchAccounts(
        "Search accounts", "Rechercher des comptes", "Hae tilejä", "Поиск аккаунтов", "Søk etter kontoer",
        "Konten suchen", "Sök konton", "Pesquisar contas", "搜索账户", "Szukaj kont",
    ),
    Current("Current", "Actuel", "Nykyinen", "Текущий", "Gjeldende", "Aktuell", "Nuvarande", "Atual", "当前", "Bieżący"),
    NotificationsTitle(
        "Notifications", "Notifications", "Ilmoitukset", "Уведомления", "Varsler",
        "Benachrichtigungen", "Aviseringar", "Notificações", "通知", "Powiadomienia",
    ),
    MarkAllRead(
        "Mark all as read", "Tout marquer comme lu", "Merkitse kaikki luetuiksi", "Отметить все как прочитанные",
        "Merk alle som lest", "Alle als gelesen markieren", "Markera alla som lästa", "Marcar tudo como lido",
        "全部标为已读", "Oznacz wszystkie jako przeczytane",
    ),
    AllCaughtUp(
        "You're all caught up", "Vous êtes à jour", "Olet ajan tasalla", "Вы всё прочитали", "Du er oppdatert",
        "Alles erledigt", "Du är ikapp", "Está tudo em dia", "您已查看全部通知", "Jesteś na bieżąco",
    ),
    JustNow("Just now", "À l'instant", "Juuri nyt", "Только что", "Akkurat nå", "Gerade eben", "Just nu", "Agora mesmo", "刚刚", "Przed chwilą"),
    MinutesAgo(
        "{0} min ago", "il y a {0} min", "{0} min sitten", "{0} мин назад", "for {0} min siden",
        "vor {0} Min.", "för {0} min sedan", "há {0} min", "{0} 分钟前", "{0} min temu",
    ),
    HoursAgo(
        "{0} h ago", "il y a {0} h", "{0} h sitten", "{0} ч назад", "for {0} t siden",
        "vor {0} Std.", "för {0} tim sedan", "há {0} h", "{0} 小时前", "{0} godz. temu",
    ),
    BrowseCategories(
        "Browse categories", "Parcourir les catégories", "Selaa luokkia", "Категории", "Bla gjennom kategorier",
        "Kategorien durchsuchen", "Bläddra bland kategorier", "Explorar categorias", "浏览分类", "Przeglądaj kategorie",
    ),
    ProductsCount(
        "{0} products", "{0} produits", "{0} tuotetta", "Товаров: {0}", "{0} produkter",
        "{0} Produkte", "{0} produkter", "{0} produtos", "{0} 件产品", "Produkty: {0}",
    ),
    PartNumber(
        "Part number", "Référence", "Osanumero", "Артикул", "Delenummer",
        "Teilenummer", "Artikelnummer", "Referência", "零件编号", "Numer części",
    ),
    Specifications(
        "Specifications", "Caractéristiques", "Tekniset tiedot", "Характеристики", "Spesifikasjoner",
        "Technische Daten", "Specifikationer", "Especificações", "规格", "Specyfikacja",
    ),
    AddToCart(
        "Add to cart", "Ajouter au panier", "Lisää ostoskoriin", "В корзину", "Legg i handlekurv",
        "In den Warenkorb", "Lägg i varukorg", "Adicionar ao carrinho", "加入购物车", "Dodaj do koszyka",
    ),
    CartTitle(
        "Cart", "Panier", "Ostoskori", "Корзина", "Handlekurv",
        "Warenkorb", "Varukorg", "Carrinho", "购物车", "Koszyk",
    ),
    CartEmpty(
        "Your cart is empty", "Votre panier est vide", "Ostoskorisi on tyhjä", "Корзина пуста", "Handlekurven er tom",
        "Ihr Warenkorb ist leer", "Din varukorg är tom", "O seu carrinho está vazio", "购物车是空的", "Twój koszyk jest pusty",
    ),
    ReviewOrder(
        "Review order", "Vérifier la commande", "Tarkista tilaus", "Проверить заказ", "Se over bestillingen",
        "Bestellung prüfen", "Granska beställningen", "Rever encomenda", "查看订单", "Przejrzyj zamówienie",
    ),
    OrderTotal(
        "Total", "Total", "Yhteensä", "Итого", "Totalt",
        "Gesamt", "Totalt", "Total", "合计", "Razem",
    ),
    PlaceOrder(
        "Place order", "Passer la commande", "Tee tilaus", "Оформить заказ", "Legg inn bestilling",
        "Bestellung aufgeben", "Lägg beställning", "Fazer encomenda", "提交订单", "Złóż zamówienie",
    ),
    RequestQuote(
        "Request a quote", "Demander un devis", "Pyydä tarjous", "Запросить предложение", "Be om tilbud",
        "Angebot anfordern", "Begär offert", "Pedir orçamento", "申请报价", "Poproś o wycenę",
    ),
    OrderPlacedTitle(
        "Order placed", "Commande passée", "Tilaus tehty", "Заказ оформлен", "Bestilling lagt inn",
        "Bestellung aufgegeben", "Beställning lagd", "Encomenda feita", "订单已提交", "Zamówienie złożone",
    ),
    OrderPlacedMessage(
        "Your order {0} has been received.", "Votre commande {0} a bien été reçue.", "Tilauksesi {0} on vastaanotettu.", "Ваш заказ {0} принят.", "Bestillingen din {0} er mottatt.",
        "Ihre Bestellung {0} ist eingegangen.", "Din beställning {0} har mottagits.", "A sua encomenda {0} foi recebida.", "您的订单 {0} 已收到。", "Twoje zamówienie {0} zostało przyjęte.",
    ),
    QuoteSubmittedTitle(
        "Quote requested", "Devis demandé", "Tarjous pyydetty", "Запрос отправлен", "Tilbud forespurt",
        "Angebot angefordert", "Offert begärd", "Orçamento pedido", "已申请报价", "Wycena zamówiona",
    ),
    QuoteSubmittedMessage(
        "Your quote request {0} has been submitted.", "Votre demande de devis {0} a été envoyée.", "Tarjouspyyntösi {0} on lähetetty.", "Ваш запрос {0} отправлен.", "Tilbudsforespørselen {0} er sendt.",
        "Ihre Angebotsanfrage {0} wurde gesendet.", "Din offertförfrågan {0} har skickats.", "O seu pedido de orçamento {0} foi enviado.", "您的报价申请 {0} 已提交。", "Twoja prośba o wycenę {0} została wysłana.",
    ),
    BackToShop(
        "Back to shop", "Retour à la boutique", "Takaisin kauppaan", "Назад в магазин", "Tilbake til butikken",
        "Zurück zum Shop", "Tillbaka till butiken", "Voltar à loja", "返回商店", "Wróć do sklepu",
    ),
    OrderSummary(
        "Order summary", "Récapitulatif", "Yhteenveto", "Сводка заказа", "Oppsummering",
        "Bestellübersicht", "Sammanfattning", "Resumo da encomenda", "订单摘要", "Podsumowanie zamówienia",
    ),
    MachinesTitle(
        "Machines", "Machines", "Koneet", "Машины", "Maskiner",
        "Maschinen", "Maskiner", "Máquinas", "设备", "Maszyny",
    ),
    ServiceDue(
        "Service due", "Entretien requis", "Huolto erääntyy", "Требуется ТО", "Service forfalt",
        "Wartung fällig", "Service förfallen", "Manutenção devida", "需要保养", "Wymagany serwis",
    ),
    SerialNumber(
        "Serial number", "Numéro de série", "Sarjanumero", "Серийный номер", "Serienummer",
        "Seriennummer", "Serienummer", "Número de série", "序列号", "Numer seryjny",
    ),
    LocationLabel(
        "Location", "Emplacement", "Sijainti", "Местоположение", "Plassering",
        "Standort", "Plats", "Localização", "位置", "Lokalizacja",
    ),
    OperatingHours(
        "{0} operating hours", "{0} heures de fonctionnement", "{0} käyttötuntia", "Наработка: {0} ч", "{0} driftstimer",
        "{0} Betriebsstunden", "{0} drifttimmar", "{0} horas de funcionamento", "运行 {0} 小时", "{0} godz. pracy",
    ),
    NoMachines(
        "No machines for this account", "Aucune machine pour ce compte", "Ei koneita tälle tilille", "Нет машин для этого аккаунта", "Ingen maskiner for denne kontoen",
        "Keine Maschinen für dieses Konto", "Inga maskiner för detta konto", "Sem máquinas para esta conta", "此账户没有设备", "Brak maszyn dla tego konta",
    ),
    NoManuals(
        "No manuals for this machine", "Aucun manuel pour cette machine", "Ei käyttöohjeita tälle koneelle", "Нет руководств для этой машины", "Ingen manualer for denne maskinen",
        "Keine Handbücher für diese Maschine", "Inga manualer för denna maskin", "Sem manuais para esta máquina", "此设备没有手册", "Brak instrukcji dla tej maszyny",
    ),
    PagesCount(
        "{0} pages", "{0} pages", "{0} sivua", "Страниц: {0}", "{0} sider",
        "{0} Seiten", "{0} sidor", "{0} páginas", "{0} 页", "Stron: {0}",
    ),
    PartsCatalogue(
        "Parts catalogue (IPC)", "Catalogue de pièces (IPC)", "Varaosaluettelo (IPC)", "Каталог запчастей (IPC)", "Delekatalog (IPC)",
        "Teilekatalog (IPC)", "Reservdelskatalog (IPC)", "Catálogo de peças (IPC)", "零件目录 (IPC)", "Katalog części (IPC)",
    ),
    SelectPartHint(
        "Tap a number to see the part", "Touchez un numéro pour voir la pièce", "Napauta numeroa nähdäksesi osan", "Нажмите на номер, чтобы увидеть деталь", "Trykk på et nummer for å se delen",
        "Tippen Sie auf eine Nummer, um das Teil zu sehen", "Tryck på ett nummer för att se delen", "Toque num número para ver a peça", "点击编号查看零件", "Dotknij numeru, aby zobaczyć część",
    ),
    AddedToCart(
        "Added to cart", "Ajouté au panier", "Lisätty ostoskoriin", "Добавлено в корзину", "Lagt i handlekurven",
        "Zum Warenkorb hinzugefügt", "Tillagd i varukorgen", "Adicionado ao carrinho", "已加入购物车", "Dodano do koszyka",
    ),
    OrderSavedTitle(
        "Order saved offline", "Commande enregistrée hors ligne", "Tilaus tallennettu offline-tilassa", "Заказ сохранён офлайн",
        "Bestilling lagret frakoblet", "Bestellung offline gespeichert", "Beställning sparad offline", "Encomenda guardada offline",
        "订单已离线保存", "Zamówienie zapisane offline",
    ),
    OrderSavedMessage(
        "Your order {0} will be sent when you are back online.", "Votre commande {0} sera envoyée au retour de la connexion.", "Tilauksesi {0} lähetetään, kun yhteys palaa.", "Ваш заказ {0} будет отправлен при появлении связи.",
        "Bestillingen din {0} sendes når du er online igjen.", "Ihre Bestellung {0} wird gesendet, sobald Sie wieder online sind.", "Din beställning {0} skickas när du är online igen.", "A sua encomenda {0} será enviada quando voltar a estar online.",
        "您的订单 {0} 将在恢复联网后发送。", "Twoje zamówienie {0} zostanie wysłane po odzyskaniu połączenia.",
    ),
    QuoteNeedsConnection(
        "Quote Requests need a connection. Go online to request a quote.", "Les demandes de devis nécessitent une connexion. Reconnectez-vous pour en demander un.", "Tarjouspyynnöt vaativat yhteyden. Siirry online-tilaan pyytääksesi tarjousta.", "Для запроса предложения нужна связь. Подключитесь к сети, чтобы запросить предложение.",
        "Tilbudsforespørsler krever tilkobling. Gå online for å be om tilbud.", "Angebotsanfragen benötigen eine Verbindung. Gehen Sie online, um ein Angebot anzufragen.", "Offertförfrågningar kräver anslutning. Gå online för att begära en offert.", "Os pedidos de cotação precisam de ligação. Fique online para pedir uma cotação.",
        "报价请求需要网络连接。请联网后再请求报价。", "Zapytania ofertowe wymagają połączenia. Połącz się z internetem, aby poprosić o wycenę.",
    ),
    OfflineBanner(
        "You're offline. Showing saved data.", "Vous êtes hors ligne. Données enregistrées affichées.", "Olet offline-tilassa. Näytetään tallennetut tiedot.", "Нет связи. Показаны сохранённые данные.",
        "Du er frakoblet. Viser lagrede data.", "Sie sind offline. Gespeicherte Daten werden angezeigt.", "Du är offline. Visar sparad data.", "Está offline. A mostrar dados guardados.",
        "您已离线。显示已保存的数据。", "Jesteś offline. Wyświetlane są zapisane dane.",
    ),
    CancelAction(
        "Cancel", "Annuler", "Peruuta", "Отмена",
        "Avbryt", "Abbrechen", "Avbryt", "Cancelar",
        "取消", "Anuluj",
    ),
    ProductsTitle(
        "Products", "Produits", "Tuotteet", "Товары",
        "Produkter", "Produkte", "Produkter", "Produtos",
        "产品", "Produkty",
    ),
    PartsTitle(
        "Parts", "Pièces", "Osat", "Детали",
        "Deler", "Teile", "Delar", "Peças",
        "零件", "Części",
    ),
    NoResults(
        "No results found", "Aucun résultat", "Ei tuloksia", "Ничего не найдено",
        "Ingen treff", "Keine Ergebnisse", "Inga resultat", "Sem resultados",
        "未找到结果", "Brak wyników",
    ),
    SearchPrompt(
        "Search products, parts, machines and manuals", "Recherchez produits, pièces, machines et manuels", "Hae tuotteita, osia, koneita ja käyttöohjeita", "Поиск товаров, деталей, машин и руководств",
        "Søk etter produkter, deler, maskiner og manualer", "Produkte, Teile, Maschinen und Handbücher suchen", "Sök produkter, delar, maskiner och manualer", "Pesquise produtos, peças, máquinas e manuais",
        "搜索产品、零件、设备和手册", "Szukaj produktów, części, maszyn i instrukcji",
    ),
    MyAccount(
        "My account", "Mon compte", "Oma tili", "Мой аккаунт",
        "Min konto", "Mein Konto", "Mitt konto", "A minha conta",
        "我的账户", "Moje konto",
    ),
    SettingsTitle(
        "Settings", "Paramètres", "Asetukset", "Настройки",
        "Innstillinger", "Einstellungen", "Inställningar", "Definições",
        "设置", "Ustawienia",
    ),
    OfflineMode(
        "Simulate offline mode", "Simuler le mode hors ligne", "Simuloi offline-tila", "Имитировать офлайн-режим",
        "Simuler frakoblet modus", "Offline-Modus simulieren", "Simulera offline-läge", "Simular modo offline",
        "模拟离线模式", "Symuluj tryb offline",
    ),
    PendingOrdersTitle(
        "Pending orders", "Commandes en attente", "Odottavat tilaukset", "Неотправленные заказы",
        "Ventende bestillinger", "Ausstehende Bestellungen", "Väntande beställningar", "Encomendas pendentes",
        "待发送订单", "Oczekujące zamówienia",
    ),
    NoPendingOrders(
        "No pending orders", "Aucune commande en attente", "Ei odottavia tilauksia", "Нет неотправленных заказов",
        "Ingen ventende bestillinger", "Keine ausstehenden Bestellungen", "Inga väntande beställningar", "Sem encomendas pendentes",
        "没有待发送订单", "Brak oczekujących zamówień",
    ),
    WaitingToSend(
        "Waiting to be sent", "En attente d'envoi", "Odottaa lähetystä", "Ожидает отправки",
        "Venter på å bli sendt", "Wartet auf Versand", "Väntar på att skickas", "À espera de envio",
        "等待发送", "Oczekuje na wysłanie",
    ),
    LinesCount(
        "{0} items", "{0} articles", "{0} tuotetta", "Позиций: {0}",
        "{0} varer", "{0} Artikel", "{0} artiklar", "{0} artigos",
        "{0} 件商品", "Pozycje: {0}",
    ),
    SignOutAction(
        "Sign out", "Se déconnecter", "Kirjaudu ulos", "Выйти",
        "Logg ut", "Abmelden", "Logga ut", "Terminar sessão",
        "退出登录", "Wyloguj się",
    ),
    EmailLabel(
        "Email", "E-mail", "Sähköposti", "Эл. почта",
        "E-post", "E-Mail", "E-post", "E-mail",
        "电子邮件", "E-mail",
    ),
    NameLabel(
        "Name", "Nom", "Nimi", "Имя",
        "Navn", "Name", "Namn", "Nome",
        "姓名", "Imię i nazwisko",
    ),
    AccountLabel(
        "Account", "Compte", "Tili", "Аккаунт",
        "Konto", "Konto", "Konto", "Conta",
        "账户", "Konto",
    ),
    DaysAgo(
        "{0} d ago", "il y a {0} j", "{0} pv sitten", "{0} дн. назад", "for {0} d siden",
        "vor {0} T.", "för {0} d sedan", "há {0} d", "{0} 天前", "{0} dni temu",
    ),
    // A single value is used for every language until translations are supplied.
    ActiveCarts("Active ({0})"),
    SavedCarts("Saved carts"),
    SavedCartsEmpty("You have no saved carts"),
    ItemNumber("Item no. {0}"),
    QuickAddByItemNumber("Quick add by item number"),
    CartSummary("Cart summary"),
    NumberOfLines("Number of lines"),
    Checkout("Checkout"),
    CheckoutOrderTab("Order"),
    CheckoutQuoteTab("Request for quote"),
    DeliverTo("Deliver to"),
    Change("Change"),
    RequestedDeliveryDate("Requested delivery date"),
    PoNumber("PO number"),
    CommentOptional("Comment (optional)"),
    ItemsCount("Items ({0})"),
    TotalExclVat("Total excl. VAT"),
    OrderPlacedSent("Order {0} has been sent to Sandvik. You will receive a confirmation email shortly."),
    OrderNumber("Order number"),
    TrackOrder("Track order"),
    SearchPartsComponents("Search parts and components"),
    Templates("Templates"),
    Quotations("Quotations"),
    Categories("Categories"),
    CategoriesAll("All"),
    CatalogueItems("{0} items"),
    RecommendedForFleet("Recommended for your fleet"),
    PromotionTitle("15% off DB120 maintenance kits"),
    PromotionValidUntil("Valid until 31 Dec 2026"),
    FiltersCount("Filters {0}"),
    SortRelevance("Sort: Relevance"),
    FitsMachine("Fits DB120"),
    ShowingRange("Showing 1–{0} of {1} items"),
    AddShort("Add"),
    NetPrice("Net price"),
    EachExclVat("each, excl. VAT"),
    CheckAvailability("Check availability"),
    CheckExpectedDelivery("Check expected delivery date"),
    Details("Details"),
    Product("Product"),
    FleetElectronicManuals("Electronic manuals"),
    FleetDownloadedManuals("Downloaded manuals"),
    FleetOfflineCount("{0} offline"),
    FleetKitCalendar("Maintenance kit calendar"),
    FleetDocuments("Fleet documents"),
    FleetLocation("Location"),
    FleetMachineOrders("Machine orders"),
    FleetModels3d("3D models"),
    FleetPreview("Preview"),
    FleetRecentlyViewed("Recently viewed"),
    FleetSearchMachines("Search by serial, model or site"),
    FleetSortModel("Model A–Z"),
    FleetAllCount("All {0}"),
    FleetServiceDue("{0} h service due in ~{1} h"),
    FleetEngineHoursKit("Engine hours: {0} h · Recommended kit: {1}"),
    FleetOrderKit("Order {0} h kit"),
    FleetMachineInfo("Machine info"),
    FleetDocumentsTile("Documents"),
    FleetKitsTile("Maintenance kits"),
    FleetSite("Site"),
    FleetEngineHours("Engine hours"),
    FleetMachinesCount("{0} machines"),
    ManualsTitleFor("Manuals · {0}"),
    ManualsOfflineBanner("Downloaded manuals open without internet — useful underground."),
    ManualsDownloadedCount("Downloaded {0}"),
    ManualsAllParen("All ({0})"),
    ManualsDownloadedParen("Downloaded ({0})"),
    ManualMeta("PDF · {0} MB · English"),
    ManualOffline("Offline"),
    ManualInteractive("Interactive · Parts catalogue"),
    ManualsFooter("Manuals are provided for machine {0} ({1}). Updates download automatically on Wi-Fi."),
    ManualsSearch("Search manuals, models, serial no."),
    ViewerContents("Contents"),
    ViewerSearch("Search"),
    ViewerSaved("Saved"),
    ViewerSave("Save"),
    ViewerShare("Share"),
    IpcItemNo("Item no. {0}"),
    HelpFaq("Help & FAQ"),
    ContactSupport("Contact support"),
    EditProfile("Edit profile"),
    PersonalInformation("Personal information"),
    PhoneLabel("Phone"),
    CompanyLabel("Company"),
    CustomerNoLabel("Customer no."),
    FaceIdSignIn("Sign in with Face ID"),
    PushNotifications("Push notifications"),
    OfflineData("Offline data"),
    OfflineDataSynced("Synced 5 min ago"),
    PrivacyTitle("Privacy"),
    TermsPrivacy("Terms & privacy"),
    DeleteAccount("Delete account"),
    NewCount("{0} new"),
    AppVersion("My Sandvik {0} · Prototype"),
    FilterAll("All"),
    FilterUnread("Unread ({0})"),
    FilterParts("Parts"),
    FilterMachines("Machines"),
    FilterDocuments("Documents"),
    DayToday("Today"),
    DayYesterday("Yesterday"),
    DayEarlier("Earlier"),
    EmailNotificationsHint("Email notifications can be managed in My Account →"),
    RecentSearchesTitle("Recent searches"),
    ClearRecent("Clear"),
    ScanTitle("Scan a barcode or QR code"),
    ScanSubtitle("Point your camera at a part label or machine plate"),
    PopularInFleet("Popular in your fleet"),
    PopularMaintenanceKits("Maintenance kits"),
    PopularDrillBits("Drill bits"),
    PopularFilters("Filters"),
    PopularHoses("Hoses"),
    OfflineTitle("You're offline"),
    OfflineNotice("Showing data from {0}. Orders are saved and sent later."),
    OfflineRetry("Retry"),
    OfflineAvailableTitle("Available while offline"),
    OfflineAvailableManuals("Downloaded manuals and spare parts catalogue"),
    OfflineAvailableFleet("Machines and fleet data (as of {0})"),
    OfflineAvailableOrders("Cart and orders — sent automatically when online"),
    OnlineOnly("Online only"),
    FleetOfflineFooter("Sections marked “Online only” will be available when you reconnect."),
    BackOnlineTitle("You're back online."),
    BackOnlineSent("{0} pending orders were sent."),
    BackOnlineView("View"),
    PendingWaitingSection("WAITING TO SEND ({0})"),
    PendingSavedOnDevice("Saved on this device · {0} lines"),
    PendingEstimate("Est. {0}"),
    PendingEdit("Edit"),
    PendingDelete("Delete"),
    PendingExplanation("Pending orders are sent to Sandvik automatically when you're back online. Prices and availability are confirmed then."),
    PendingSendNow("Send now"),
    PendingSendNowHint("Available when you're back online");

    private val byLanguage: Map<Language, String> = run {
        require(translations.size == Language.entries.size || translations.size == 1) {
            "$name needs one translation per language"
        }
        if (translations.size == 1) Language.entries.associateWith { translations.single() }
        else Language.entries.zip(translations).toMap()
    }

    fun inLanguage(language: Language): String = byLanguage.getValue(language)
}

fun Language.text(str: Str, vararg args: String): String =
    args.foldIndexed(str.inLanguage(this)) { index, text, arg -> text.replace("{$index}", arg) }

fun Language.timeAgo(minutes: Int): String = when {
    minutes < 1 -> text(Str.JustNow)
    minutes < 60 -> text(Str.MinutesAgo, minutes.toString())
    minutes < 1_440 -> text(Str.HoursAgo, (minutes / 60).toString())
    else -> text(Str.DaysAgo, (minutes / 1_440).toString())
}
