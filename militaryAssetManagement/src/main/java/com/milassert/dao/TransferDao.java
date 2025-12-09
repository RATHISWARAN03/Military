package com.milassert.dao;
import java.time.LocalDate;
import java.util.List;
import com.milassert.model.Transfer;

public interface TransferDao {
	public void save(Transfer t, int userId);
	public List<Transfer> findByFilters(Integer baseId, Integer assetTypeId,
            LocalDate from, LocalDate to);
}
