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
    @Column(
            columnDefinition = "bigint default 0"
    )
    @Version
    private Long version;
}
