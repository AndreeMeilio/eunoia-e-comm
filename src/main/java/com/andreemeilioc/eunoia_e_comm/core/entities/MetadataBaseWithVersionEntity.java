package com.andreemeilioc.eunoia_e_comm.core.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@MappedSuperclass
@EqualsAndHashCode(callSuper = true)
public abstract class MetadataBaseWithVersionEntity extends MetadataBaseEntity{
    @Version
    private Long version = 0L;
}
