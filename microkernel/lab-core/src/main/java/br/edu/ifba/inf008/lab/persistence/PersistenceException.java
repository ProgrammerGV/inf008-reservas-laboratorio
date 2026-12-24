package br.edu.ifba.inf008.lab.persistence;

/** Falha de acesso ao banco, com mensagem que pode ser mostrada ao usuário. */
public class PersistenceException extends RuntimeException {
    public PersistenceException(Throwable cause) {
        super("Não foi possível acessar o banco de dados. Verifique se o MariaDB está ligado.", cause);
    }
}
