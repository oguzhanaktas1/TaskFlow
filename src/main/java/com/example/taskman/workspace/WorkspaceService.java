package com.example.taskman.workspace;

import com.example.taskman.common.cache.CacheNames;
import com.example.taskman.common.exception.ApiException;
import com.example.taskman.user.User;
import com.example.taskman.user.UserRepository;
import com.example.taskman.workspace.dto.*;
import com.example.taskman.workspace.event.MemberAddedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final WorkspaceMapper workspaceMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public WorkspaceResponse create(CreateWorkspaceRequest req, Long actorId) {
        User owner = userRepository.findById(actorId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        Workspace workspace = Workspace.builder()
                .name(req.name())
                .slug(generateSlug(req.name()))
                .owner(owner)
                .build();
        workspace = workspaceRepository.save(workspace);

        WorkspaceMember ownerMember = WorkspaceMember.builder()
                .workspace(workspace)
                .user(owner)
                .role(WorkspaceRole.OWNER)
                .build();
        memberRepository.save(ownerMember);

        return workspaceMapper.toResponse(workspace);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> findAllForUser(Long userId) {
        return workspaceMapper.toResponseList(workspaceRepository.findAllByMemberUserId(userId));
    }

    @Cacheable(value = CacheNames.WORKSPACES, key = "#workspaceId")
    @Transactional(readOnly = true)
    public WorkspaceResponse findById(Long workspaceId) {
        return workspaceMapper.toResponse(getOrThrow(workspaceId));
    }

    @CacheEvict(value = CacheNames.WORKSPACES, key = "#workspaceId")
    @Transactional
    public WorkspaceResponse update(Long workspaceId, UpdateWorkspaceRequest req) {
        Workspace workspace = getOrThrow(workspaceId);
        workspace.setName(req.name());
        return workspaceMapper.toResponse(workspaceRepository.save(workspace));
    }

    @CacheEvict(value = CacheNames.WORKSPACES, key = "#workspaceId")
    @Transactional
    public void delete(Long workspaceId) {
        workspaceRepository.delete(getOrThrow(workspaceId));
    }

    @Transactional(readOnly = true)
    public List<WorkspaceMemberResponse> getMembers(Long workspaceId) {
        return workspaceMapper.toMemberResponseList(
                memberRepository.findByWorkspaceIdWithUser(workspaceId));
    }

    @CacheEvict(value = CacheNames.WORKSPACES, key = "#workspaceId")
    @Transactional
    public WorkspaceMemberResponse addMember(Long workspaceId, AddMemberRequest req, Long actorId) {
        if (req.role() == WorkspaceRole.OWNER) {
            throw ApiException.badRequest("Cannot assign OWNER role");
        }

        Workspace workspace = getOrThrow(workspaceId);
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> ApiException.notFound("User not found: " + req.email()));

        if (memberRepository.existsByWorkspaceIdAndUserId(workspaceId, user.getId())) {
            throw ApiException.conflict("User is already a member");
        }

        WorkspaceMember member = WorkspaceMember.builder()
                .workspace(workspace)
                .user(user)
                .role(req.role())
                .build();
        WorkspaceMemberResponse response = workspaceMapper.toMemberResponse(memberRepository.save(member));

        eventPublisher.publishEvent(new MemberAddedEvent(
                workspaceId, workspace.getName(), actorId, user.getId()));

        return response;
    }

    @Transactional
    public WorkspaceMemberResponse updateMemberRole(Long workspaceId, Long targetUserId, UpdateMemberRoleRequest req) {
        if (req.role() == WorkspaceRole.OWNER) {
            throw ApiException.badRequest("Cannot assign OWNER role via this endpoint");
        }

        WorkspaceMember member = memberRepository.findByWorkspaceIdAndUserId(workspaceId, targetUserId)
                .orElseThrow(() -> ApiException.notFound("Member not found"));

        if (member.getRole() == WorkspaceRole.OWNER) {
            throw ApiException.badRequest("Cannot change the workspace owner's role");
        }

        member.setRole(req.role());
        return workspaceMapper.toMemberResponse(memberRepository.save(member));
    }

    @CacheEvict(value = CacheNames.WORKSPACES, key = "#workspaceId")
    @Transactional
    public void removeMember(Long workspaceId, Long targetUserId, Long actorId) {
        WorkspaceMember target = memberRepository.findByWorkspaceIdAndUserId(workspaceId, targetUserId)
                .orElseThrow(() -> ApiException.notFound("Member not found"));

        if (target.getRole() == WorkspaceRole.OWNER) {
            throw ApiException.badRequest("Cannot remove the workspace owner");
        }

        // Başkasını çıkarıyorsa yetki katmanını kontrol et
        if (!actorId.equals(targetUserId)) {
            WorkspaceMember actor = memberRepository.findByWorkspaceIdAndUserId(workspaceId, actorId)
                    .orElseThrow(() -> ApiException.forbidden("Access denied"));
            if (actor.getRole() == WorkspaceRole.ADMIN && target.getRole() != WorkspaceRole.MEMBER) {
                throw ApiException.forbidden("Admins can only remove members");
            }
        }

        memberRepository.delete(target);
    }

    Workspace getOrThrow(Long workspaceId) {
        return workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> ApiException.notFound("Workspace not found"));
    }

    private String generateSlug(String name) {
        String base = name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (!workspaceRepository.existsBySlug(base)) return base;

        String slug;
        do {
            slug = base + "-" + UUID.randomUUID().toString().substring(0, 6);
        } while (workspaceRepository.existsBySlug(slug));
        return slug;
    }
}
