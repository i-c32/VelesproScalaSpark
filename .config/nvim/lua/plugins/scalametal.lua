return {
  "scalameta/nvim-metals",
  dependencies = {
    "nvim-lua/plenary.nvim",
  },
  ft = { "scala", "sbt", "java" },
  opts = function()
    local metals_config = require("metals").bare_config()

    -- Opciones opcionales de Metals
    metals_config.settings = {
      inlayHints = {
        hintsInPatternMatch = { enable = true },
        implicitArguments = { enable = true },
        implicitConversions = { enable = true },
        inferredTypes = { enable = true },
        typeParameters = { enable = true }, -- Reemplaza a "typeHintsWithTypeParams"
      },
      superMethodLensesEnabled = true,
      enableSemanticHighlighting = true
    }

    metals_config.init_options.statusBarProvider = "on"

    metals_config.on_attach = function(client, bufnr)
	    -- Activar renderizado de Inlay Hints (Neovim 0.10+)
      if vim.lsp.inlay_hint then
        vim.lsp.inlay_hint.enable(true, { bufnr = bufnr })
      end

      -- Configurar el motor de depuración/ejecución (nvim-dap)
      require("metals").setup_dap()

      -- Mapeos de teclado inspirados en los atajos de IntelliJ IDEA
      local map = vim.keymap.set
      local opts = { buffer = bufnr, silent = true }

      -- Navegación e Inspección de Código
      map("n", "gd", vim.lsp.buf.definition, vim.tbl_extend("force", opts, { desc = "Ir a definición (IntelliJ: F12 / Ctrl+B)" }))
      map("n", "gi", vim.lsp.buf.implementation, vim.tbl_extend("force", opts, { desc = "Ir a implementación (IntelliJ: Ctrl+Alt+B)" }))
      map("n", "gr", vim.lsp.buf.references, vim.tbl_extend("force", opts, { desc = "Buscar usos (IntelliJ: Alt+F7)" }))
      map("n", "K", vim.lsp.buf.hover, vim.tbl_extend("force", opts, { desc = "Documentación e información (IntelliJ: Ctrl+Q)" }))
      map("n", "<leader>cl", vim.lsp.codelens.run, vim.tbl_extend("force", opts, { desc = "Ejecutar Test/Main desde lente" }))

      -- Refactorización y Arreglos
      map("n", "<leader>ca", vim.lsp.buf.code_action, vim.tbl_extend("force", opts, { desc = "Acciones de código / Quick Fix (IntelliJ: Alt+Enter)" }))
      map("n", "<leader>rn", vim.lsp.buf.rename, vim.tbl_extend("force", opts, { desc = "Renombrar símbolo (IntelliJ: Shift+F6)" }))
      map("n", "<leader>fm", vim.lsp.buf.format, vim.tbl_extend("force", opts, { desc = "Formatear archivo con Scalafmt (IntelliJ: Ctrl+Alt+L)" }))

      -- Herramientas del Proyecto (SBT / Metals)
      map("n", "<leader>mi", "<cmd>MetalsImportBuild<CR>", vim.tbl_extend("force", opts, { desc = "Re-sincronizar proyecto SBT (Re-import Build)" }))
      map("n", "<leader>mb", "<cmd>MetalsBspSwitch<CR>", vim.tbl_extend("force", opts, { desc = "Cambiar Build Server (BSP / Bloop / SBT)" }))
      map("n", "<leader>mc", "<cmd>MetalsCompileClean<CR>", vim.tbl_extend("force", opts, { desc = "Limpiar y recompilar proyecto" }))

      -- Alternar visibilidad de Inlay Hints
      map("n", "<leader>th", function()
        vim.lsp.inlay_hint.enable(not vim.lsp.inlay_hint.is_enabled({ bufnr = bufnr }), { bufnr = bufnr })
      end, vim.tbl_extend("force", opts, { desc = "Alternar/Ocultar Inlay Hints" }))
    end

    return metals_config
  end,
  config = function(self, metals_config)
    local nvim_metals_group = vim.api.nvim_create_augroup("nvim-metals", { clear = true })
    vim.api.nvim_create_autocmd("FileType", {
      pattern = self.ft,
      callback = function()
        require("metals").initialize_or_attach(metals_config)
      end,
      group = nvim_metals_group,
    })
  end,
}
