package com.milassert.dao;
import java.sql.Connection;
import java.time.LocalDate;
import com.milassert.model.Dashboard;

public interface DashboardDao {
	 public Dashboard computeSummary(Integer baseId, Integer assetTypeId,
             LocalDate from, LocalDate to);
	  public long computeOpening(Connection conn, Integer baseId, Integer assetTypeId, LocalDate from);
	  public long sum(Connection conn, String baseSql,
              Integer baseId, Integer assetTypeId,
              LocalDate from, LocalDate to,
              String dateColumn);
	  public long sum(Connection conn, String baseSql,
              Integer baseId, Integer assetTypeId,
              LocalDate from, LocalDate to,
              String dateColumn,
              Boolean toBase, Boolean fromBase);
	  public long sum(Connection conn, String baseSql,
              Integer baseId, Integer assetTypeId,
              LocalDate from, LocalDate to,
              String dateColumn,
              LocalDate onlyBefore,
              Boolean toBase, Boolean fromBase);
	  public long sumAssignments(Connection conn, Integer baseId, Integer assetTypeId,
              LocalDate from, LocalDate to, String status);
	  public long sumAssignmentsBefore(Connection conn, Integer baseId, Integer assetTypeId,
              LocalDate before, String status);
	  public long sumTransfersForOpening(Connection conn, Integer baseId, Integer assetTypeId,
              LocalDate before, boolean incoming);
}
