package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
@Mapper
public interface ExpiredMapper {

    /**
     * 查询一批已经到期、但状态仍为可用的证书，并在当前事务里锁住这些行。
     * 处理过的行会变成 EXPIRED，下一次查询会自动拿到剩余行，不需要游标。
     */
    @Select("SELECT id " +
            "FROM certificate " +
            "WHERE status IN ('VALID', 'EXPIRING') " +
            "AND deleted = 0 " +
            "AND expire_date IS NOT NULL " +
            "AND expire_date < #{today} " +
            "ORDER BY expire_date, id " +
            "LIMIT #{batchSize} " +
            "FOR UPDATE")
    List<Long> selectExpiredForUpdate(@Param("today") LocalDate today,
                                      @Param("batchSize") int batchSize);

    int updateExpired(@Param("expiredIds") List<Long> expiredIds);
}
