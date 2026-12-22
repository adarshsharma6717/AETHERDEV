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
    DaysAgo(
        "{0} d ago", "il y a {0} j", "{0} pv sitten", "{0} дн. назад", "for {0} d siden",
        "vor {0} T.", "för {0} d sedan", "há {0} d", "{0} 天前", "{0} dni temu",
    );

    private val byLanguage: Map<Language, String> = run {
        require(translations.size == Language.entries.size) { "$name needs one translation per language" }
        Language.entries.zip(translations).toMap()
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
