package com.milassert.dao;
import java.time.LocalDate;
import java.util.List;
import com.milassert.model.Purchase;

public interface PurchaseDao {
	public void save(Purchase p, int userId);
	 public List<Purchase> findByFilters(Integer baseId, Integer assetTypeId,
             LocalDate from, LocalDate to);
}
