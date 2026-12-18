package com.example.data

object SampleDataSeeder {

    val allPlatforms: List<MarketplacePlatform> = listOf(
        MarketplacePlatform("meesho", "Meesho", "Direct seller API sync", "M", 0xFFD81B60),
        MarketplacePlatform("flipkart", "Flipkart", "Seller Hub integration", "FK", 0xFF2563EB),
        MarketplacePlatform("amazon", "Amazon", "Add from the web panel", "a", 0xFFEA580C),
        MarketplacePlatform("myntra", "Myntra", "Add from the web panel", "M", 0xFFF43F5E),
        MarketplacePlatform("shopdeck", "ShopDeck", "D2C storefront sync", "SD", 0xFF4F46E5),
        MarketplacePlatform("shopify", "Shopify", "Custom store connector", "S", 0xFF15803D),
        MarketplacePlatform("ajio", "AJIO", "Brand portal sync", "A", 0xFF334155),
        MarketplacePlatform("snapdeal", "Snapdeal", "Marketplace order sync", "SD", 0xFFE11D48),
        MarketplacePlatform("nykaa", "Nykaa", "Fashion & beauty sync", "N", 0xFFEC4899),
        MarketplacePlatform("firstcry", "FirstCry", "Kids & apparel sync", "FC", 0xFF0284C7),
        MarketplacePlatform("tatacliq", "Tata CLiQ", "Enterprise catalog sync", "TC", 0xFF9333EA),
        MarketplacePlatform("citymall", "CityMall", "Social commerce sync", "CM", 0xFF0D9488),
        MarketplacePlatform("woocommerce", "WooCommerce", "WordPress store API", "WC", 0xFF7C3AED)
    )

    val initialStores = listOf(
        StoreEntity(
            id = "store_amz_1",
            storeName = "Demo Fashion Amazon",
            marketplace = "Amazon",
            sellerId = "9290001",
            cid = "69001",
            uid = "8100",
            email = "DEMO-AMAZON"
        ),
        StoreEntity(
            id = "store_fk_1",
            storeName = "Demo Fashion Flipkart",
            marketplace = "Flipkart",
            sellerId = "9290002",
            cid = "69002",
            uid = "8101",
            email = "DEMO-FLIPKART"
        ),
        StoreEntity(
            id = "store_msh_1",
            storeName = "Demo Fashion Meesho",
            marketplace = "Meesho",
            sellerId = "9290003",
            cid = "69003",
            uid = "8102",
            email = "demofashion"
        ),
        StoreEntity(
            id = "store_msh_2",
            storeName = "Demo Sarees Meesho",
            marketplace = "Meesho",
            sellerId = "9290004",
            cid = "69004",
            uid = "8103",
            email = "demosarees"
        ),
        StoreEntity(
            id = "store_myn_1",
            storeName = "Demo Fashion Myntra",
            marketplace = "Myntra",
            sellerId = "9290005",
            cid = "69005",
            uid = "8104",
            email = "demomyntra"
        )
    )

    val initialInventory = listOf(
        InventoryItemEntity("SUT-GRN-S", "SUT-GRN-S", "Bottle Green Salwar Suit", "S", 48, "Surat Ethnic Mills", 749, "green_suit", "Flipkart"),
        InventoryItemEntity("SUT-GRN-M", "SUT-GRN-M", "Bottle Green Salwar Suit", "M", 65, "Surat Ethnic Mills", 749, "green_suit", "Meesho"),
        InventoryItemEntity("SUT-GRN-L", "SUT-GRN-L", "Bottle Green Salwar Suit", "L", 38, "Surat Ethnic Mills", 749, "green_suit", "Meesho"),
        InventoryItemEntity("SET-LVD-S", "SET-LVD-S", "Lavender Palazzo Set", "S", 48, "Jaipur Looms", 899, "lavender_palazzo", "Flipkart"),
        InventoryItemEntity("SET-LVD-M", "SET-LVD-M", "Lavender Palazzo Set", "M", 54, "Jaipur Looms", 899, "lavender_palazzo", "Meesho"),
        InventoryItemEntity("SET-LVD-XL", "SET-LVD-XL", "Lavender Palazzo Set", "XL", 29, "Jaipur Looms", 899, "lavender_palazzo", "Amazon"),
        InventoryItemEntity("KRT-MST-L", "KRT-MST-L", "Mustard Block Print Kurti", "L", 90, "Sanganer Prints", 549, "mustard_kurti", "Meesho"),
        InventoryItemEntity("KRT-MRN-XL", "KRT-MRN-XL", "Maroon Printed Cotton Kurti", "XL", 44, "Sanganer Prints", 599, "mustard_kurti", "Flipkart"),
        InventoryItemEntity("BLK-KRT-S", "BLK-KRT-S", "Black Embroidered Kurta Set", "S", 65, "Lucknowi Craft", 1049, "black_kurta", "Meesho"),
        InventoryItemEntity("BLK-KRT-L", "BLK-KRT-L", "Black Embroidered Kurta Set", "L", 32, "Lucknowi Craft", 1049, "black_kurta", "Amazon"),
        InventoryItemEntity("DUP-RED-FREE", "DUP-RED-FREE", "Red Bandhani Dupatta", "Free", 156, "Kutch Artisans", 349, "red_dupatta", "Meesho"),
        InventoryItemEntity("ANK-NVY-L", "ANK-NVY-L", "Navy Blue Anarkali Kurta", "L", 41, "Jaipur Looms", 1199, "navy_anarkali", "Meesho"),
        InventoryItemEntity("SAR-TEL-FREE", "SAR-TEL-FREE", "Teal Georgette Saree", "Free", 72, "Surat Saree House", 1299, "teal_saree", "Meesho")
    )

    fun buildInitialOrders(): List<OrderEntity> {
        val list = mutableListOf<OrderEntity>()

        // 1. UPCOMING (6 orders)
        val upcomingSpecs = listOf(
            Triple("OD430000000000413901", "SUT-GRN-M", "Bottle Green Salwar Suit"),
            Triple("OD430000000000413902", "SET-LVD-S", "Lavender Palazzo Set"),
            Triple("300000422901", "KRT-MST-L", "Mustard Block Print Kurti"),
            Triple("408-0427059-0008101", "BLK-KRT-L", "Black Embroidered Kurta Set"),
            Triple("300000422902", "DUP-RED-FREE", "Red Bandhani Dupatta"),
            Triple("MYN-8841023101", "ANK-NVY-L", "Navy Blue Anarkali Kurta")
        )
        upcomingSpecs.forEachIndexed { i, (oid, sku, name) ->
            val store = initialStores[i % initialStores.size]
            list += OrderEntity(
                orderId = oid,
                subOrderId = "${oid}_1",
                sku = sku,
                styleId = sku,
                productName = name,
                size = sku.substringAfterLast("-"),
                qty = 1,
                marginEstimate = 320.0 + (i * 15),
                sellingPrice = 799.0 + (i * 50),
                marketplace = store.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = "2026-11-12",
                dispatchScanDate = "2026-11-13",
                awb = "AWB990100$i",
                courier = if (store.marketplace == "Flipkart") "Ekart" else "Valmo",
                status = OrderStatus.UPCOMING.name,
                paymentStatus = PaymentStatus.UNPAID.name,
                expectedAmount = 680.0 + (i * 35),
                paidAmount = 0.0,
                imageKey = imageForSku(sku)
            )
        }

        // 2. PENDING (18 orders across Flipkart, Meesho, Amazon, Myntra, 3 dates)
        val pendingSeed = listOf(
            OrderSeed("OD430000000000414027", "SUT-GRN-S", "Bottle Green Salwar Suit", "S", 1, 349.20, "Flipkart", "store_fk_1", "2026-11-12", "FKPP10414027", "Ekart"),
            OrderSeed("300000423121", "SUT-GRN-L", "Bottle Green Salwar Suit", "L", 1, 349.20, "Meesho", "store_msh_1", "2026-11-12", "VL5609851001", "Valmo"),
            OrderSeed("OD430000000000423757", "SET-LVD-S", "Lavender Palazzo Set", "S", 1, 349.20, "Flipkart", "store_fk_1", "2026-11-12", "FKPP10423757", "Ekart"),
            OrderSeed("408-0427059-0008193", "SET-LVD-XL", "Lavender Palazzo Set", "XL", 1, 329.20, "Amazon", "store_amz_1", "2026-11-12", "AMZ771008193", "Delhivery"),
            OrderSeed("300000413025", "KRT-MST-L", "Mustard Block Print Kurti", "L", 1, 245.50, "Meesho", "store_msh_1", "2026-11-12", "DL101737152005", "Delhivery"),
            OrderSeed("300000422798", "BLK-KRT-S", "Black Embroidered Kurta Set", "S", 1, 410.00, "Meesho", "store_msh_2", "2026-11-12", "SF431178359701", "Shadowfax"),
            OrderSeed("300000422799", "DUP-RED-FREE", "Red Bandhani Dupatta", "Free", 2, 195.00, "Meesho", "store_msh_2", "2026-11-12", "VL5609851009", "Valmo"),
            OrderSeed("MYN-8841023499", "ANK-NVY-L", "Navy Blue Anarkali Kurta", "L", 1, 430.00, "Myntra", "store_myn_1", "2026-11-11", "MYNT554023499", "Ekart"),
            OrderSeed("OD430000000000414099", "KRT-MRN-XL", "Maroon Printed Cotton Kurti", "XL", 1, 280.00, "Flipkart", "store_fk_1", "2026-11-11", "FKPP10414099", "Ekart"),
            OrderSeed("300000423188", "SAR-TEL-FREE", "Teal Georgette Saree", "Free", 1, 465.00, "Meesho", "store_msh_2", "2026-11-11", "XB891014069861", "Xpress Bees"),
            OrderSeed("408-0427059-0008250", "BLK-KRT-L", "Black Embroidered Kurta Set", "L", 1, 390.00, "Amazon", "store_amz_1", "2026-11-11", "AMZ771008250", "Delhivery"),
            OrderSeed("300000423210", "SUT-GRN-M", "Bottle Green Salwar Suit", "M", 1, 349.20, "Meesho", "store_msh_1", "2026-11-10", "VL5609851020", "Valmo"),
            OrderSeed("300000423211", "SET-LVD-M", "Lavender Palazzo Set", "M", 1, 335.00, "Meesho", "store_msh_1", "2026-11-10", "SF431178359722", "Shadowfax"),
            OrderSeed("OD430000000000414115", "KRT-MST-L", "Mustard Block Print Kurti", "L", 1, 255.00, "Flipkart", "store_fk_1", "2026-11-10", "FKPP10414115", "Ekart"),
            OrderSeed("MYN-8841023512", "SET-LVD-S", "Lavender Palazzo Set", "S", 1, 355.00, "Myntra", "store_myn_1", "2026-11-10", "MYNT554023512", "Delhivery"),
            OrderSeed("300000423255", "SAR-TEL-FREE", "Teal Georgette Saree", "Free", 1, 470.00, "Meesho", "store_msh_2", "2026-11-12", "VL5609851055", "Valmo")
        )
        pendingSeed.forEach { s ->
            val store = initialStores.first { it.id == s.storeId }
            list += OrderEntity(
                orderId = s.orderId,
                subOrderId = "${s.orderId}_1",
                sku = s.sku,
                styleId = s.sku,
                productName = s.name,
                size = s.size,
                qty = s.qty,
                marginEstimate = s.margin,
                sellingPrice = s.margin + 420.0,
                marketplace = s.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = s.date,
                dispatchScanDate = s.date,
                awb = s.awb,
                courier = s.courier,
                status = OrderStatus.PENDING.name,
                paymentStatus = PaymentStatus.UNPAID.name,
                expectedAmount = s.margin + 360.0,
                paidAmount = 0.0,
                imageKey = imageForSku(s.sku)
            )
        }

        // 3. ACCEPTED (2 orders waiting for label generation)
        list += OrderEntity(
            orderId = "300000421801",
            subOrderId = "300000421801_1",
            sku = "SUT-GRN-M",
            styleId = "SUT-GRN-M",
            productName = "Bottle Green Salwar Suit",
            size = "M",
            qty = 1,
            marginEstimate = 345.0,
            sellingPrice = 799.0,
            marketplace = "Meesho",
            storeId = "store_msh_1",
            storeName = "Demo Fashion Meesho",
            orderDate = "2026-11-12",
            dispatchScanDate = "2026-11-12",
            awb = "VL5609850801",
            courier = "Valmo",
            status = OrderStatus.ACCEPTED.name,
            paymentStatus = PaymentStatus.UNPAID.name,
            expectedAmount = 710.0,
            paidAmount = 0.0,
            imageKey = "green_suit"
        )
        list += OrderEntity(
            orderId = "OD430000000000413802",
            subOrderId = "430000000000413802_1",
            sku = "KRT-MST-L",
            styleId = "KRT-MST-L",
            productName = "Mustard Block Print Kurti",
            size = "L",
            qty = 1,
            marginEstimate = 240.0,
            sellingPrice = 599.0,
            marketplace = "Flipkart",
            storeId = "store_fk_1",
            storeName = "Demo Fashion Flipkart",
            orderDate = "2026-11-12",
            dispatchScanDate = "2026-11-12",
            awb = "FKPP10413802",
            courier = "Ekart",
            status = OrderStatus.ACCEPTED.name,
            paymentStatus = PaymentStatus.UNPAID.name,
            expectedAmount = 520.0,
            paidAmount = 0.0,
            imageKey = "mustard_kurti"
        )

        // 4. LABELS (6 orders ready for label PDF download)
        val labelsSeed = listOf(
            OrderSeed("OD430000000000414020", "SUT-GRN-S", "Bottle Green Salwar Suit", "S", 1, 349.20, "Flipkart", "store_fk_1", "2026-11-12", "FKPP10414020", "Delhivery"),
            OrderSeed("300000423750", "SET-LVD-S", "Lavender Palazzo Set", "S", 1, 349.20, "Meesho", "store_msh_1", "2026-11-12", "EC4500112233", "Ecom Express"),
            OrderSeed("408-0427059-0008155", "SET-LVD-XL", "Lavender Palazzo Set", "XL", 1, 329.20, "Amazon", "store_amz_1", "2026-11-12", "AMZ4500118155", "Ecom Express"),
            OrderSeed("300000413021", "KRT-MST-L", "Mustard Block Print Kurti", "L", 1, 250.00, "Meesho", "store_msh_1", "2026-11-12", "DL101737152001", "Delhivery"),
            OrderSeed("300000413260", "ANK-NVY-L", "Navy Blue Anarkali Kurta", "L", 1, 415.00, "Meesho", "store_msh_2", "2026-11-12", "DL461466853690", "Delhivery"),
            OrderSeed("300000413261", "DUP-RED-FREE", "Red Bandhani Dupatta", "Free", 1, 185.00, "Meesho", "store_msh_2", "2026-11-12", "VL5609851261", "Valmo")
        )
        labelsSeed.forEach { s ->
            val store = initialStores.first { it.id == s.storeId }
            list += OrderEntity(
                orderId = s.orderId,
                subOrderId = "${s.orderId}_1",
                sku = s.sku,
                styleId = s.sku,
                productName = s.name,
                size = s.size,
                qty = s.qty,
                marginEstimate = s.margin,
                sellingPrice = s.margin + 420.0,
                marketplace = s.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = s.date,
                dispatchScanDate = s.date,
                awb = s.awb,
                courier = s.courier,
                status = OrderStatus.LABELS.name,
                paymentStatus = PaymentStatus.UNPAID.name,
                expectedAmount = s.margin + 360.0,
                paidAmount = 0.0,
                imageKey = imageForSku(s.sku)
            )
        }

        // 5. PACKED (8 orders ready for Scan Dispatched -> RTD)
        val packedAwbs = listOf(
            Triple("300000413026", "DL101737152006", "KRT-MST-L"),
            Triple("300000413262", "DL461466853691", "ANK-NVY-L"),
            Triple("300000413171", "XB455474330329", "KRT-MST-L"),
            Triple("300000413263", "VL5609851263", "SUT-GRN-M"),
            Triple("OD430000000000414201", "FKPP10414201", "SET-LVD-S"),
            Triple("408-0427059-0008301", "AMZ4500118301", "BLK-KRT-L"),
            Triple("300000413264", "SF431178359750", "SAR-TEL-FREE"),
            Triple("300000413265", "VL5609851265", "DUP-RED-FREE")
        )
        packedAwbs.forEachIndexed { i, (oid, awb, sku) ->
            val store = initialStores[i % initialStores.size]
            list += OrderEntity(
                orderId = oid,
                subOrderId = "${oid}_1",
                sku = sku,
                styleId = sku,
                productName = productForSku(sku),
                size = sku.substringAfterLast("-"),
                qty = 1,
                marginEstimate = 310.0 + i * 12,
                sellingPrice = 749.0,
                marketplace = store.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = "2026-11-11",
                dispatchScanDate = "2026-11-12",
                awb = awb,
                courier = if (awb.startsWith("DL")) "Delhivery" else if (awb.startsWith("VL")) "Valmo" else if (awb.startsWith("SF")) "Shadowfax" else if (awb.startsWith("XB")) "Xpress Bees" else "Ekart",
                status = OrderStatus.PACKED.name,
                paymentStatus = PaymentStatus.UNPAID.name,
                expectedAmount = 690.0,
                paidAmount = 0.0,
                imageKey = imageForSku(sku)
            )
        }

        // 6. RTD (5 orders, including 2 with Dispatch Errors for Alerts tab)
        val rtdSeed = listOf(
            Triple("300000439526", "VL560985145601", "KRT-MRN-XL"),
            Triple("300000439559", "SF874585949137", "SUT-GRN-S"),
            Triple("300000439560", "DL101737152099", "BLK-KRT-S"),
            Triple("OD430000000000439561", "FKPP10439561", "SET-LVD-S"),
            Triple("300000439562", "VL560985145602", "DUP-RED-FREE")
        )
        rtdSeed.forEachIndexed { i, (oid, awb, sku) ->
            val store = if (i % 2 == 0) initialStores[2] else initialStores[3]
            list += OrderEntity(
                orderId = oid,
                subOrderId = "${oid}_1",
                sku = sku,
                styleId = sku,
                productName = productForSku(sku),
                size = sku.substringAfterLast("-"),
                qty = 1,
                marginEstimate = 325.0,
                sellingPrice = 799.0,
                marketplace = store.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = "2026-11-11",
                dispatchScanDate = "2026-11-11",
                awb = awb,
                courier = if (awb.startsWith("SF")) "Shadowfax" else "Valmo",
                packetId = "PKT379962592$i",
                status = OrderStatus.RTD.name,
                paymentStatus = PaymentStatus.UNPAID.name,
                expectedAmount = 720.0,
                paidAmount = 0.0,
                errorCategory = if (i < 2) ErrorCategory.ERROR_DISPATCH.name else ErrorCategory.NONE.name,
                errorNote = if (i < 2) "Pickup delayed > 48 hrs at RTD" else "",
                isTodayDispatched = i >= 2,
                imageKey = imageForSku(sku)
            )
        }

        // 7. PICKUP_DONE (4 orders)
        repeat(4) { i ->
            val sku = listOf("SUT-GRN-M", "SET-LVD-M", "KRT-MST-L", "BLK-KRT-S")[i]
            val store = initialStores[i % initialStores.size]
            list += OrderEntity(
                orderId = "30000043100$i",
                subOrderId = "30000043100${i}_1",
                sku = sku,
                styleId = sku,
                productName = productForSku(sku),
                size = sku.substringAfterLast("-"),
                qty = 1,
                marginEstimate = 310.0,
                sellingPrice = 760.0,
                marketplace = store.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = "2026-11-10",
                dispatchScanDate = "2026-11-11",
                awb = "VL560985900$i",
                courier = "Valmo",
                packetId = "PKT77889900$i",
                status = OrderStatus.PICKUP_DONE.name,
                paymentStatus = PaymentStatus.UNPAID.name,
                expectedAmount = 690.0,
                paidAmount = 0.0,
                isTodayDispatched = true,
                imageKey = imageForSku(sku)
            )
        }

        // 8. SHIPPED (12 orders across Paid, Unpaid, and Payment Issues)
        val shippedSkus = listOf("SET-LVD-S", "DUP-RED-FREE", "SAR-TEL-FREE", "SUT-GRN-M", "KRT-MST-L", "BLK-KRT-S", "ANK-NVY-L", "KRT-MRN-XL")
        for (i in 0 until 12) {
            val sku = shippedSkus[i % shippedSkus.size]
            val store = initialStores[i % initialStores.size]
            val isPaid = i >= 6
            val hasPayIssue = i in 0..2
            val expected = 680.0 + (i * 25)
            val paid = if (isPaid) expected else if (hasPayIssue) expected - 180.0 else 0.0
            list += OrderEntity(
                orderId = "OD43000000000045909$i",
                subOrderId = "43000000000045909${i}_1",
                sku = sku,
                styleId = sku,
                productName = productForSku(sku),
                size = sku.substringAfterLast("-"),
                qty = 1,
                marginEstimate = 330.0,
                sellingPrice = expected + 90.0,
                marketplace = store.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = if (i % 2 == 0) "2026-11-05" else "2026-10-28",
                dispatchScanDate = if (i % 2 == 0) "2026-11-06" else "2026-10-29",
                awb = "FMPP176797466$i",
                courier = if (store.marketplace == "Flipkart") "Ekart" else "Delhivery",
                packetId = "PKT459090$i",
                status = OrderStatus.SHIPPED.name,
                paymentStatus = when {
                    isPaid -> PaymentStatus.PAID.name
                    hasPayIssue -> PaymentStatus.ISSUE.name
                    else -> PaymentStatus.UNPAID.name
                },
                expectedAmount = expected,
                paidAmount = paid,
                errorCategory = if (hasPayIssue) ErrorCategory.PAYMENT_ISSUE.name else ErrorCategory.NONE.name,
                errorNote = if (hasPayIssue) "Short settlement (-₹180 deduction)" else "",
                imageKey = imageForSku(sku)
            )
        }

        // 9. CANCELLED (4 orders - including XB455474330327 from the video!)
        val cancelledSeed = listOf(
            Triple("300000413127", "XB455474330327", "KRT-MST-L"),
            Triple("300000413128", "VL560985330328", "SUT-GRN-S"),
            Triple("OD430000000000413129", "FKPP10413129", "SET-LVD-S"),
            Triple("408-0427059-0008999", "AMZ4500118999", "BLK-KRT-L")
        )
        cancelledSeed.forEachIndexed { i, (oid, awb, sku) ->
            val store = initialStores[i % initialStores.size]
            list += OrderEntity(
                orderId = oid,
                subOrderId = "${oid}_1",
                sku = sku,
                styleId = sku,
                productName = productForSku(sku),
                size = sku.substringAfterLast("-"),
                qty = 1,
                marginEstimate = 290.0,
                sellingPrice = 699.0,
                marketplace = store.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = "2026-11-12",
                dispatchScanDate = "2026-11-12",
                awb = awb,
                courier = if (awb.startsWith("XB")) "Xpress Bees" else "Valmo",
                status = OrderStatus.CANCELLED.name,
                paymentStatus = PaymentStatus.PAID.name,
                expectedAmount = 0.0,
                paidAmount = 0.0,
                imageKey = imageForSku(sku)
            )
        }

        // 10. RETURNS PENDING (6 orders - including Error Returns & Wrong Return sample!)
        val returnSeed = listOf(
            ReturnSeed("300000417388", "SF431178359715", "SET-LVD-S", "Shadowfax", "store_msh_1", ErrorCategory.ERROR_RETURN, "Customer Return - Delivered (unscanned > 7d)"),
            ReturnSeed("300000537558", "XB891014069869", "SAR-TEL-FREE", "Valmo", "store_msh_2", ErrorCategory.ERROR_RETURN, "Customer Return - Delivered"),
            ReturnSeed("300000537535", "XB891014069869B", "SUT-GRN-S", "Xpress Bees", "store_msh_1", ErrorCategory.ERROR_RETURN, "Customer Return - Delivered"),
            ReturnSeed("OD430000000000532257", "DL789102194658", "KRT-MRN-XL", "Delhivery", "store_fk_1", ErrorCategory.ERROR_RETURN, "Customer Return (RTO) - Intransit"),
            ReturnSeed("300000468256", "VL560985238169", "SET-LVD-M", "Xpress Bees", "store_msh_1", ErrorCategory.NONE, ""),
            ReturnSeed("300000468257", "FMPP691444644215", "KRT-MST-L", "Ekart", "store_fk_1", ErrorCategory.NONE, "")
        )
        returnSeed.forEach { r ->
            val store = initialStores.first { it.id == r.storeId }
            list += OrderEntity(
                orderId = r.orderId,
                subOrderId = "${r.orderId}_1",
                sku = r.sku,
                styleId = r.sku,
                productName = productForSku(r.sku),
                size = r.sku.substringAfterLast("-"),
                qty = 1,
                marginEstimate = 320.0,
                sellingPrice = 799.0,
                marketplace = store.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = "2026-11-01",
                dispatchScanDate = "2026-11-02",
                awb = r.awb,
                courier = r.courier,
                status = OrderStatus.RETURN_PENDING.name,
                paymentStatus = PaymentStatus.UNPAID.name,
                expectedAmount = 710.0,
                paidAmount = 0.0,
                errorCategory = r.err.name,
                errorNote = r.errNote,
                imageKey = imageForSku(r.sku)
            )
        }

        // 11. RETURN_RECEIVED & RECOVERED (5 orders with recovered claims = ₹4,076 total!)
        val recoveredAmounts = listOf(850.0, 920.0, 740.0, 816.0, 750.0) // sums to 4076!
        recoveredAmounts.forEachIndexed { i, recAmt ->
            val sku = listOf("SUT-GRN-M", "SET-LVD-S", "BLK-KRT-S", "ANK-NVY-L", "SAR-TEL-FREE")[i]
            val store = initialStores[i % initialStores.size]
            list += OrderEntity(
                orderId = "30000040100$i",
                subOrderId = "30000040100${i}_1",
                sku = sku,
                styleId = sku,
                productName = productForSku(sku),
                size = sku.substringAfterLast("-"),
                qty = 1,
                marginEstimate = 330.0,
                sellingPrice = 850.0,
                marketplace = store.marketplace,
                storeId = store.id,
                storeName = store.storeName,
                orderDate = "2026-10-18",
                dispatchScanDate = "2026-10-19",
                awb = "VL560980010$i",
                courier = "Valmo",
                status = if (i < 3) OrderStatus.WRONG_RETURN.name else OrderStatus.RETURN_RECEIVED.name,
                paymentStatus = PaymentStatus.RECOVERED.name,
                expectedAmount = recAmt,
                paidAmount = recAmt,
                recoveredAmount = recAmt,
                isTodayReceived = i == 4,
                imageKey = imageForSku(sku)
            )
        }

        return list
    }

    val initialTickets = listOf(
        ClaimTicketEntity(
            ticketId = "TKT880291",
            orderId = "300000401000",
            awb = "VL5609800100",
            sku = "SUT-GRN-M",
            storeName = "Demo Fashion Meesho",
            marketplace = "Meesho",
            ticketType = TicketType.WRONG_RETURN.name,
            issueReason = "Wrong Product",
            packetCondition = "Intact",
            description = "Customer returned old used kurti instead of Bottle Green Salwar Suit.",
            packetId = "PKT55527301901",
            status = "Recovered",
            createdAt = "2026-11-10 14:22"
        ),
        ClaimTicketEntity(
            ticketId = "TKT880304",
            orderId = "OD430000000000459090",
            awb = "FMPP1767974660",
            sku = "SET-LVD-S",
            storeName = "Demo Fashion Amazon",
            marketplace = "Amazon",
            ticketType = TicketType.PAYMENT_ISSUE.name,
            issueReason = "Short Payment",
            packetCondition = "Intact",
            description = "Weight fee overcharged by ₹180 on settlement.",
            packetId = "PKT4590900",
            status = "Under Review",
            createdAt = "2026-11-11 18:05"
        )
    )

    val initialNotifications = listOf(
        TaskNotificationEntity(
            taskCode = "#4126",
            title = "Auto Sync Completed",
            summary = "Synced 5 stores • 16 Pending • 6 Labels ready",
            details = "MEESHO Demo Fashion Meesho: synced • MEESHO Demo Sarees Meesho: synced • FLIPKART Demo Fashion Flipkart: synced • AMAZON Demo Fashion Amazon: synced • MYNTRA Demo Fashion Myntra: synced",
            totalCount = 5,
            successCount = 5,
            failedCount = 0,
            isProcessing = false,
            createdAt = "2026-11-12 09:00 AM"
        )
    )

    val initialSupportMessages = listOf(
        SupportMessageEntity(
            sender = "SUPPORT",
            message = "Namaste! Welcome to Quick_OMS Support. How can we help with your orders, labels, or marketplace sync today?",
            timestamp = "09:15 AM"
        )
    )

    val initialDeliveryOtps = listOf(
        DeliveryOtpEntry("Valmo", "Demo Fashion Meesho", "****0001", "DEMO939005", "4821", 5697, 7, "Meesho"),
        DeliveryOtpEntry("Valmo", "Demo Sarees Meesho", "****0001", "DEMO939006", "9056", 5697, 3, "Meesho"),
        DeliveryOtpEntry("Delhivery", "Demo Fashion Meesho", "****0001", "DEMO939005", "3377", 8397, 4, "Meesho"),
        DeliveryOtpEntry("Shadowfax", "Demo Sarees Meesho", "****0001", "DEMO939006", "6140", 8397, 2, "Meesho")
    )

    val flipkartHandoverOtps = listOf(
        DeliveryOtpEntry("Ekart Logistics", "Demo Fashion Flipkart", "****8821", "FKHUB-SURAT-02", "7392", 4215, 11, "Flipkart"),
        DeliveryOtpEntry("Delhivery Surface", "Demo Fashion Flipkart", "****8821", "FKHUB-SURAT-02", "2914", 4215, 5, "Flipkart")
    )

    fun imageForSku(sku: String): String = when {
        sku.contains("GRN") -> "green_suit"
        sku.contains("LVD") -> "lavender_palazzo"
        sku.contains("MST") || sku.contains("MRN") -> "mustard_kurti"
        sku.contains("BLK") -> "black_kurta"
        sku.contains("DUP") -> "red_dupatta"
        sku.contains("ANK") -> "navy_anarkali"
        else -> "teal_saree"
    }

    fun productForSku(sku: String): String = when {
        sku.contains("GRN") -> "Bottle Green Salwar Suit"
        sku.contains("LVD") -> "Lavender Palazzo Set"
        sku.contains("MST") -> "Mustard Block Print Kurti"
        sku.contains("MRN") -> "Maroon Printed Cotton Kurti"
        sku.contains("BLK") -> "Black Embroidered Kurta Set"
        sku.contains("DUP") -> "Red Bandhani Dupatta"
        sku.contains("ANK") -> "Navy Blue Anarkali Kurta"
        else -> "Teal Georgette Saree"
    }

    private data class OrderSeed(
        val orderId: String,
        val sku: String,
        val name: String,
        val size: String,
        val qty: Int,
        val margin: Double,
        val marketplace: String,
        val storeId: String,
        val date: String,
        val awb: String,
        val courier: String
    )

    private data class ReturnSeed(
        val orderId: String,
        val awb: String,
        val sku: String,
        val courier: String,
        val storeId: String,
        val err: ErrorCategory,
        val errNote: String
    )
}
