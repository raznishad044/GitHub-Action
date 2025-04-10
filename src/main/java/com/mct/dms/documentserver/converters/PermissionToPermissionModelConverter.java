//package com.mct.dms.documentserver.converters;
//
//import com.mct.dms.documentserver.models.filemodel.CommentGroup;
//import com.mct.dms.documentserver.models.filemodel.PermissionModel;
//import com.mct.dms.entities.Group;
//import com.mct.dms.entities.Permission;
//import org.modelmapper.Converter;
//import org.modelmapper.spi.MappingContext;
//import org.springframework.stereotype.Component;
//
//import java.util.Collections;
//import java.util.List;
//import java.util.Objects;
//import java.util.stream.Collectors;
//
//@Component
//public class PermissionToPermissionModelConverter implements Converter<Permission, PermissionModel> {
//
//    @Override
//    public PermissionModel convert(MappingContext<Permission, PermissionModel> context) {
//        Permission source = context.getSource();
//
//        if (source == null) return null;
//
//        PermissionModel destination = new PermissionModel();
//
//        destination.setId(source.getId());
//        destination.setComment(source.getComment());
//        destination.setCopy(source.getCopy());
//        destination.setDownload(source.getDownload());
//        destination.setEdit(source.getEdit());
//        destination.setPrint(source.getPrint());
//        destination.setFillForms(source.getFillForms());
//        destination.setModifyFilter(source.getModifyFilter());
//        destination.setModifyContentControl(source.getModifyContentControl());
//        destination.setReview(source.getReview());
//        destination.setChat(source.getChat());
//        destination.setProtect(source.getProtect());
//
//        // Map group names for reviewGroups
//        if (source.getReviewGroups() != null) {
//            destination.setReviewGroups(
//                    source.getReviewGroups().stream()
//                            .map(Group::getName)
//                            .collect(Collectors.toList())
//            );
//        }
//
//        // Map userInfoGroups
//        if (source.getUserInfoGroups() != null) {
//            destination.setUserInfoGroups(
//                    source.getUserInfoGroups().stream()
//                            .map(Group::getName)
//                            .collect(Collectors.toList())
//            );
//        }
//
//        // Create CommentGroup and populate
//        CommentGroup commentGroup = new CommentGroup();
//
//        if (source.getCommentsViewGroups() != null) {
//            commentGroup.setView(
//                    source.getCommentsViewGroups().stream()
//                            .map(Group::getName)
//                            .collect(Collectors.toList())
//            );
//        }
//
//        if (source.getCommentsEditGroups() != null) {
//            commentGroup.setEdit(
//                    source.getCommentsEditGroups().stream()
//                            .map(Group::getName)
//                            .collect(Collectors.toList())
//            );
//        }
//
//        if (source.getCommentsRemoveGroups() != null) {
//            commentGroup.setRemove(
//                    source.getCommentsRemoveGroups().stream()
//                            .map(Group::getName)
//                            .collect(Collectors.toList())
//            );
//        }
//
//        destination.setCommentGroups(commentGroup);
//
//        return destination;
//    }
//}
//
//
//
//
