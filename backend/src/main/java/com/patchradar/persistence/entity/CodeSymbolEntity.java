package com.patchradar.persistence.entity;

import com.patchradar.common.enums.SymbolKind;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A declaration extracted from a source file during parsing. */
@Entity
@Table(name = "code_symbols")
@Getter
@Setter
@NoArgsConstructor
public class CodeSymbolEntity {

    @Column(name = "analysis_id", nullable = false)
    private UUID analysisId;

    @Column(name = "file_path", nullable = false, length = 1000)
    private String filePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "symbol_kind", nullable = false, length = 32)
    private SymbolKind symbolKind;

    @Column(name = "name", nullable = false, length = 300)
    private String name;

    @Column(name = "qualified_name", length = 600)
    private String qualifiedName;

    @Column(name = "signature", length = 1000)
    private String signature;

    @Column(name = "package_name", length = 400)
    private String packageName;

    @Column(name = "enclosing_class", length = 600)
    private String enclosingClass;

    @Column(name = "start_line", nullable = false)
    private int startLine;

    @Column(name = "end_line")
    private Integer endLine;

    @Column(name = "modifiers", length = 300)
    private String modifiers;

    @Column(name = "annotations", length = 2000)
    private String annotations;

    @Column(name = "is_spring_component", nullable = false)
    private boolean springComponent;

    @Column(name = "endpoint_method", length = 10)
    private String endpointMethod;

    @Column(name = "endpoint_path", length = 500)
    private String endpointPath;

    @Column(name = "source_snippet", length = 4000)
    private String sourceSnippet;
}