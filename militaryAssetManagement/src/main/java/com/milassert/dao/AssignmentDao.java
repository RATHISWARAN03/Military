package com.milassert.dao;
import java.time.LocalDate;
import java.util.List;
import com.milassert.model.Assignment;

public interface AssignmentDao {
	public void save(Assignment a, int userId);
	  public List<Assignment> findByFilters(Integer baseId, Integer assetTypeId,
              LocalDate from, LocalDate to, String status);
}
