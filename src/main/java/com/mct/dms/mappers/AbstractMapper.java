/**
 *
 * (c) Copyright Ascensio System SIA 2024
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package com.mct.dms.mappers;

import java.util.Objects;

import com.mct.dms.documentserver.models.filemodel.PermissionModel;
import com.mct.dms.dto.UserDto;
import com.mct.dms.entities.User;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.mct.dms.controller.UserController;
import com.mct.dms.documentserver.models.AbstractModel;
import com.mct.dms.entities.AbstractEntity;

public abstract class AbstractMapper<E extends AbstractEntity, M extends AbstractModel> implements Mapper<E, M> {

    private static final Logger log = LoggerFactory.getLogger(AbstractMapper.class);

    @Autowired
    protected ModelMapper mapper;

    private final Class<M> modelClass;

    protected AbstractMapper(final Class<M> modelClassParam) {
        this.modelClass = modelClassParam;
    }

    @Override
    public M toModel(final E entity) {
        return Objects.isNull(entity) ? null : mapper.map(entity, modelClass);
    }

    protected Converter<E, M> modelConverter() {
        return context -> {
            E source = context.getSource();
            M destination = context.getDestination();
            handleSpecificFields(source, destination);
            return destination;
        };
    }

    protected abstract void handleSpecificFields(E source, M destination);
}

