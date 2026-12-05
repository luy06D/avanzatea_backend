package com.avanza.tea.iam.application.queries;

public class GetUserByIdQuery {
    private final Long idUser;

    public GetUserByIdQuery(Long idUser) {
        this.idUser = idUser;
    }

    public Long getIdUser() {
        return idUser;
    }
}
