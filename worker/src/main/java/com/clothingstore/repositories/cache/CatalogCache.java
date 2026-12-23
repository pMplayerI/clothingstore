package com.clothingstore.repositories.cache;

import java.util.Collection;

/** The backend fills this cache. The worker only drops what an order made stale. */
public interface CatalogCache {
    void evictAfterStockChange(Collection<String> productSlugs);
}
