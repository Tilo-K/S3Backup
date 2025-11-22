package dev.tilok.Entities;

import java.io.InputStream;

public record FileStream(InputStream stream,  long contentLength) {
}
