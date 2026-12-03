package com.lojajogos.catalogo.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public final class Json {

    private final String s;
    private int i = 0;

    private Json(String s) {
        this.s = s;
    }


    public static Object parse(String texto) {
        Json p = new Json(texto);
        p.pularEspacos();
        Object valor = p.lerValor();
        p.pularEspacos();
        if (p.i != p.s.length()) {
            throw new IllegalArgumentException("JSON inválido: conteúdo após o fim do valor");
        }
        return valor;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObjeto(String texto) {
        Object v = parse(texto);
        if (!(v instanceof Map)) {
            throw new IllegalArgumentException("JSON inválido: era esperado um objeto { ... }");
        }
        return (Map<String, Object>) v;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> parseLista(String texto) {
        Object v = parse(texto);
        if (!(v instanceof List)) {
            throw new IllegalArgumentException("JSON inválido: era esperada uma lista [ ... ]");
        }
        return (List<Object>) v;
    }

    private Object lerValor() {
        char c = olhar();
        switch (c) {
            case '{': return lerObjeto();
            case '[': return lerLista();
            case '"': return lerTexto();
            case 't': esperar("true");  return Boolean.TRUE;
            case 'f': esperar("false"); return Boolean.FALSE;
            case 'n': esperar("null");  return null;
            default:  return lerNumero();
        }
    }

    private Map<String, Object> lerObjeto() {
        Map<String, Object> mapa = new LinkedHashMap<>();
        i++; // {
        pularEspacos();
        if (olhar() == '}') {
            i++;
            return mapa;
        }
        while (true) {
            pularEspacos();
            if (olhar() != '"') throw erro();
            String chave = lerTexto();
            pularEspacos();
            if (olhar() != ':') throw erro();
            i++;
            pularEspacos();
            mapa.put(chave, lerValor());
            pularEspacos();
            char c = olhar();
            i++;
            if (c == '}') return mapa;
            if (c != ',') throw erro();
        }
    }

    private List<Object> lerLista() {
        List<Object> lista = new ArrayList<>();
        i++; // [
        pularEspacos();
        if (olhar() == ']') {
            i++;
            return lista;
        }
        while (true) {
            pularEspacos();
            lista.add(lerValor());
            pularEspacos();
            char c = olhar();
            i++;
            if (c == ']') return lista;
            if (c != ',') throw erro();
        }
    }

    private String lerTexto() {
        StringBuilder sb = new StringBuilder();
        i++; // abre aspas
        while (true) {
            char c = olhar();
            i++;
            if (c == '"') return sb.toString();
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            char e = olhar();
            i++;
            switch (e) {
                case '"':  sb.append('"');  break;
                case '\\': sb.append('\\'); break;
                case '/':  sb.append('/');  break;
                case 'b':  sb.append('\b'); break;
                case 'f':  sb.append('\f'); break;
                case 'n':  sb.append('\n'); break;
                case 'r':  sb.append('\r'); break;
                case 't':  sb.append('\t'); break;
                case 'u':
                    if (i + 4 > s.length()) throw erro();
                    try {
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                    } catch (NumberFormatException ex) {
                        throw erro();
                    }
                    i += 4;
                    break;
                default: throw erro();
            }
        }
    }

    private Double lerNumero() {
        int inicio = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
            i++;
        }
        if (inicio == i) throw erro();
        try {
            return Double.valueOf(s.substring(inicio, i));
        } catch (NumberFormatException ex) {
            throw erro();
        }
    }

    private void esperar(String palavra) {
        if (!s.startsWith(palavra, i)) throw erro();
        i += palavra.length();
    }

    private char olhar() {
        if (i >= s.length()) throw erro();
        return s.charAt(i);
    }

    private void pularEspacos() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
    }

    private IllegalArgumentException erro() {
        return new IllegalArgumentException("JSON inválido perto da posição " + i);
    }

    public static String escrever(Object valor) {
        StringBuilder sb = new StringBuilder();
        escrever(sb, valor);
        return sb.toString();
    }

    private static void escrever(StringBuilder sb, Object v) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof String) {
            escreverTexto(sb, (String) v);
        } else if (v instanceof Number || v instanceof Boolean) {
            sb.append(v);
        } else if (v instanceof Map) {
            sb.append('{');
            boolean primeiro = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet()) {
                if (!primeiro) sb.append(',');
                primeiro = false;
                escreverTexto(sb, String.valueOf(e.getKey()));
                sb.append(':');
                escrever(sb, e.getValue());
            }
            sb.append('}');
        } else if (v instanceof Iterable) {
            sb.append('[');
            boolean primeiro = true;
            for (Object item : (Iterable<?>) v) {
                if (!primeiro) sb.append(',');
                primeiro = false;
                escrever(sb, item);
            }
            sb.append(']');
        } else {
            escreverTexto(sb, v.toString());
        }
    }

    private static void escreverTexto(StringBuilder sb, String t) {
        sb.append('"');
        for (int k = 0; k < t.length(); k++) {
            char c = t.charAt(k);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }
}