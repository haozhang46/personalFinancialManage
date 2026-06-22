package com.pfm.backend.agent.mapper;

import com.pfm.backend.agent.domain.AgentConfirmation;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AgentConfirmationMapper {

    @Insert("""
            INSERT INTO agent_confirmation (user_id, type, description, payload, status)
            VALUES (#{userId}, #{type}, #{description}, #{payload}, #{status})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AgentConfirmation confirmation);

    @Results(id = "agentConfirmationResult", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "type", column = "type"),
            @Result(property = "description", column = "description"),
            @Result(property = "payload", column = "payload"),
            @Result(property = "status", column = "status"),
            @Result(property = "createdAt", column = "created_at")
    })
    @Select("""
            SELECT * FROM agent_confirmation
            WHERE user_id = #{userId} AND status = 'PENDING'
            ORDER BY created_at ASC
            """)
    List<AgentConfirmation> findPendingByUserId(Long userId);

    @ResultMap("agentConfirmationResult")
    @Select("""
            SELECT * FROM agent_confirmation
            WHERE id = #{id} AND user_id = #{userId} AND status = 'PENDING'
            """)
    AgentConfirmation findPendingByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Update("""
            UPDATE agent_confirmation SET status = #{status}
            WHERE id = #{id} AND user_id = #{userId} AND status = 'PENDING'
            """)
    int updateStatus(@Param("id") Long id, @Param("userId") Long userId, @Param("status") String status);
}
