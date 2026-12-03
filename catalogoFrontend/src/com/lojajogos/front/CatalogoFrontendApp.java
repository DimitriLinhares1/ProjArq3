package com.lojajogos.front;

import com.lojajogos.front.client.CatalogoClient;
import com.lojajogos.front.controller.CadastroJogoController;
import com.lojajogos.front.view.TelaCadastro;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class CatalogoFrontendApp {

    public static void main(String[] args) {
        String urlServico = args.length > 0 ? args[0] : "http://localhost:8080";

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorado) {
        
        }

        CatalogoClient cliente = new CatalogoClient(urlServico);
        CadastroJogoController controller = new CadastroJogoController(cliente);

        SwingUtilities.invokeLater(() -> new TelaCadastro(controller).setVisible(true));
    }
}

//cd C:\caminho\para\catalogoFrontend
//(Get-ChildItem -Recurse src -Filter *.java).FullName | Out-File -Encoding ascii sources.txt
//javac --release 11 -encoding UTF-8 -d out "@sources.txt"
//java -cp out com.lojajogos.front.CatalogoFrontendApp