# Fast food LLM application

This is a simple application that uses a large language model (LLM) to generate fast food menu items from a natural
language description of the items to order.

The application uses an Ollama local model. The default LLM to use is a Deepseek model (9GB), but you can use any
Ollama model available.

# Installation

Execute the following command to execute Ollama and Open Web UI:

```bash
make up
```

The web UI of Ollama should be available at http://localhost:3002.

If you want to change the default Ollama model, you can create a file named `.env` in the root directory of the
project with the LLM_MODEL variable with the correct name of the model. See
the [.env.example file in the repo](.env.example) for an example.

# Usage

To start the application, execute the following command:

```bash
make run
```

To run the tests, you can type:

```bash
make test
```

NOTE: If you don't know or don't want to install sbtn server, you can replace the command `sbtn` with `sbt` in the
Makefile.
