/*
 *  Esquire frameworks (tm)
 *  pacPack service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/28/2026 mir0n  v2.0.7 -- created: the queries of the user group, its path and its members
 */

package pro.mir0n.esquire.pacPack.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pro.mir0n.esquire.pacMan.jpa.entity.EsqUserGroupJpa;

@Repository
public interface EsqUserGroupRepository extends JpaRepository<EsqUserGroupJpa, String> {

    @NativeQuery
    EsqUserGroupJpa detailGroup(@Param("id") String id, @Param("rootPath") String rootPath);

    @NativeQuery
    EsqUserGroupJpa detailGroupForUpdate(@Param("id") String id, @Param("rootPath") String rootPath);

    @Modifying(clearAutomatically = true, flushAutomatically = false)
    @Transactional
    @NativeQuery
    int updateGroup(@Param("id") String id,
        @Param("name") String name,
        @Param("desc") String desc,
        @Param("changeNo") Long changeNo,
        @Param("uid") String uid,
        @Param("correlationId") String correlationId,
        @Param("requestId") String requestId
    );

    @Modifying(clearAutomatically = true, flushAutomatically = false)
    @Transactional
    @NativeQuery
    int deleteGroup(@Param("id") String id);

    @Modifying(clearAutomatically = true, flushAutomatically = false)
    @Transactional
    @NativeQuery
    int deleteEntityPath(@Param("id") String id);

    @NativeQuery
    Integer candidateKindForUpdate(@Param("groupId") String groupId, @Param("userId") String userId);

    @NativeQuery
    Integer memberKind(@Param("groupId") String groupId, @Param("userId") String userId);

    @Modifying(clearAutomatically = true, flushAutomatically = false)
    @Transactional
    @NativeQuery
    int insertMember(@Param("groupId") String groupId, @Param("userId") String userId);

    @Modifying(clearAutomatically = true, flushAutomatically = false)
    @Transactional
    @NativeQuery
    int deleteMember(@Param("groupId") String groupId, @Param("userId") String userId);
}
