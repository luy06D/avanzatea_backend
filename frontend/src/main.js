// Libreria Boostrap
import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap/dist/js/bootstrap.bundle.min.js'
import 'bootstrap-icons/font/bootstrap-icons.css'
import './style.css'


import principal from './assets/img/principal2.png'
import organizacion from './assets/img/card1.jpg'
import visuales from './assets/img/visuales.jpg'
import seguimiento from './assets/img/seguimiento.jpg'
import acompañamiento from './assets/img/acompañamiento.jpg'
import opcion1 from './assets/img/opcion1.jpg'
import opcion2 from './assets/img/opcion2.jpg'
import {
    setupCounter
} from './counter.js'


document.querySelector('#app').innerHTML = `
    <main>
        <header>
            <nav class="navbar navbar-expand-lg custom-navbar py-3 " id="inicio" >
                <div class="container">
                    <a class="navbar-brand brand-logo  " href="#">
                        <span class="brand-blue icon-main">Avanza</span><span class="brand-teal">TEA</span>
                    </a>

                    <button class="navbar-toggler border-0 shadow-none" type="button" data-bs-toggle="collapse"
                        data-bs-target="#navMenu">
                        <span class="navbar-toggler-icon"></span>
                    </button>

                     <div class="collapse navbar-collapse" id="navMenu">
                        <ul class="navbar-nav ms-auto mb-2 mb-lg-0 gap-lg-3">
                            <li class="nav-item">
                                <a class="nav-link custom-nav-link active" href="#">Inicio</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link custom-nav-link" href="#funciones">Funciones</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link custom-nav-link" href="#funcionalidad">Como funciona</a>
                            </li>   
                            <li class="nav-item">
                                <a class="nav-link custom-nav-link" href="#planes">Planes</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link custom-nav-link" href="#contacto">Contacto</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link custom-nav-link" href="#">Ingresar</a>
                            </li>
                        </ul>
                    </div>
                </div>
            </nav>
        </header>

        <section class="hero-section d-flex align-items-center">
            <div class="container">
                <div class="row align-items-center g-5">

                    <div class="col-lg-6">
                        <h1 class="hero-title">
                            AvanzaTEA: <span class="text-dark-blue">Un espacio</span><br>
                            <span class="text-dark-blue">para</span> <span class="title-final">avanzar juntos</span>
                        </h1>
                        <p class="hero-description my-5">
                            Una plataforma de apoyo y acompañamiento que reúne herramientas, recursos y seguimiento para
                            personas con TEA, sus familias y terapeutas, facilitando la organización de rutinas,
                            actividades y metas.
                        </p>

                        <div class="d-flex flex-wrap align-items-center gap-3">
                            <a href="/src/pages/auth/login.html"  class="btn btn-purple d-inline-flex align-items-center">
                            EMPIEZA AQUÍ <i class="bi bi-arrow-right-short fs-4"></i>
                            </a>
                        </div>
                    </div>

                    <div class="col-lg-6 text-center">
                        <img src="${principal}" alt="Ilustración AvanzaTEA" class="img-fluid hero-img">
                    </div>

                </div>
            </div>
        </section>
        <section id="funciones" class="py-5 min-vh-100">
            <div class="container">
                <div class="text-center mb-5">
                    <h1 class="funcio-title">
                        <span class="text-dark-blue">¿Qué puedes hacer con </span><br>
                        <span class="title-final">AvanzaTEA?</span>
                    </h1>
                    <p class="funcio-description my-3 mx-auto" style="max-width: 850px;">
                        Una plataforma de apoyo y acompañamiento que reúne herramientas, recursos y seguimiento para
                        personas con TEA.
                    </p>
                </div>

                <div class="row justify-content-center g-4 text-center">

                    <div class="col-12 col-md-6 col-lg-4">
                        <div class="card  h-100 ">
                            <img src="${organizacion}" class="card-img-custom card-img-top" alt="...">
                            <div class="card-body">
                                <h6 class="card-title">Organización</h6>
                                <p class="card-text">Descripción breve de la herramienta o recurso disponible.</p>
                            </div>
                        </div>
                    </div>

                    <div class="col-12 col-md-6 col-lg-4">
                        <div class="card h-100 ">
                            <img src="${visuales}" class="card-img-top" alt="...">
                            <div class="card-body">
                                <h6 class="card-title">Recursos Visuales</h6>
                                <p class="card-text">Descripción breve de la herramienta o recurso disponible.</p>
                            </div>
                        </div>
                    </div>

                    <!-- Tarjeta 3 -->
                    <div class="col-12 col-md-6 col-lg-4">
                        <div class="card h-100 ">
                            <img src="${seguimiento}" class="card-img-top" alt="...">
                            <div class="card-body">
                                <h6 class="card-title">Seguimiento</h6>
                                <p class="card-text">Descripción breve de la herramienta o recurso disponible.</p>
                            </div>
                        </div>
                    </div>
                      <!-- Tarjeta 3 -->
                    <div class="col-12 col-md-6 col-lg-4">
                        <div class="card h-100 ">
                            <img src="${acompañamiento}" class="card-img-top" alt="...">
                            <div class="card-body">
                                <h6 class="card-title">Acompañamiento</h6>
                                <p class="card-text">Descripción breve de la herramienta o recurso disponible.</p>
                            </div>
                        </div>
                    </div>
                      <!-- Tarjeta 3 -->
                    <div class="col-12 col-md-6 col-lg-4">
                        <div class="card h-100 ">
                            <img src="${opcion1}" class="card-img-top" alt="...">
                            <div class="card-body">
                                <h6 class="card-title">Título 3</h6>
                                <p class="card-text">Descripción breve de la herramienta o recurso disponible.</p>
                            </div>
                        </div>
                    </div>
                      <!-- Tarjeta 3 -->
                    <div class="col-12 col-md-6 col-lg-4">
                        <div class="card h-100 ">
                            <img src="${opcion2}" class="card-img-top" alt="...">
                            <div class="card-body">
                                <h6 class="card-title">Título 3</h6>
                                <p class="card-text">Descripción breve de la herramienta o recurso disponible.</p>
                            </div>
                        </div>
                    </div>

                </div>
            </div>
        </section>

        <section id="funcionalidad" class="py-5 min-vh-100">
            <div class="container">
                <div class="process-heading text-center">
                    <span class="process-eyebrow">ASÍ FUNCIONA AVANZATEA</span>
                    <h2>Un proceso claro para acompañar cada avance</h2>
                    <p>Organiza el trabajo terapéutico, acompaña la ejecución y conserva el progreso de cada paciente.</p>
                </div>

                <div class="process-flow">
                    <article class="process-step">
                        <div class="process-number">1</div>
                        <div class="process-icon"><i class="bi bi-calendar2-check"></i></div>
                        <h3>Planificación y personalización</h3>
                        <p>Define metas, rutinas y actividades según las necesidades de cada paciente.</p>
                    </article>

                    <div class="process-connector" aria-hidden="true"><i class="bi bi-arrow-right"></i></div>

                    <article class="process-step">
                        <div class="process-number">2</div>
                        <div class="process-icon"><i class="bi bi-play-circle"></i></div>
                        <h3>Ejecución guiada en casa</h3>
                        <p>Realiza las actividades planificadas y acompaña cada logro paso a paso.</p>
                    </article>

                    <div class="process-connector" aria-hidden="true"><i class="bi bi-arrow-right"></i></div>

                    <article class="process-step">
                        <div class="process-number">3</div>
                        <div class="process-icon"><i class="bi bi-clipboard2-data"></i></div>
                        <h3>Registro y toma de decisiones</h3>
                        <p>Guarda los resultados y visualiza el avance para tomar mejores decisiones.</p>
                    </article>
                </div>
            </div>
        </section>

         <section id="planes" class="py-5 min-vh-100">
            <div class="container">
                <div class="plans-heading text-center">
                    <span class="process-eyebrow">PLANES PARA CADA NECESIDAD</span>
                    <h2>Elige la forma de avanzar juntos</h2>
                    <p>Soluciones flexibles para familias, profesionales y centros especializados.</p>
                </div>

                <div class="row g-4 justify-content-center align-items-stretch">
                    <div class="col-12 col-md-6 col-lg-4">
                        <article class="plan-card h-100">
                            <div class="plan-icon"><i class="bi bi-house-heart"></i></div>
                            <span class="plan-type">PARA FAMILIAS</span>
                            <h3>Plan básico</h3>
                            <p class="plan-description">Organiza el día a día y acompaña los avances desde casa.</p>
                            <div class="plan-price"><span>S/</span> 0 <small>/ mes</small></div>
                            <ul class="plan-features">
                                <li><i class="bi bi-check2"></i> 1 perfil de paciente</li>
                                <li><i class="bi bi-check2"></i> Rutinas y actividades visuales</li>
                                <li><i class="bi bi-check2"></i> Registro de avances básicos</li>
                            </ul>
                            <a href="#inicio" class="btn plan-button plan-button-outline">Comenzar gratis</a>
                        </article>
                    </div>

                    <div class="col-12 col-md-6 col-lg-4">
                        <article class="plan-card plan-card-featured h-100">
                            <span class="plan-badge">MÁS ELEGIDO</span>
                            <div class="plan-icon"><i class="bi bi-person-workspace"></i></div>
                            <span class="plan-type">PARA PROFESIONALES</span>
                            <h3>Plan profesional</h3>
                            <p class="plan-description">Centraliza la gestión terapéutica y el seguimiento de tus pacientes.</p>
                            <div class="plan-price"><span>S/</span> 49 <small>/ mes</small></div>
                            <ul class="plan-features">
                                <li><i class="bi bi-check2"></i> Por definir</li>
                                <li><i class="bi bi-check2"></i> Por definir</li>
                                <li><i class="bi bi-check2"></i> Por definir</li>
                                <li><i class="bi bi-check2"></i> Por definir</li>
                            </ul>
                            <a href="#contacto" class="btn plan-button plan-button-primary">Elegir profesional</a>
                        </article>
                    </div>

                    <div class="col-12 col-md-6 col-lg-4">
                        <article class="plan-card h-100">
                            <div class="plan-icon"><i class="bi bi-buildings"></i></div>
                            <span class="plan-type">PARA CENTROS Y CLÍNICAS</span>
                            <h3>Plan premium</h3>
                            <p class="plan-description">Coordina equipos, pacientes y sedes en una sola plataforma.</p>
                            <div class="plan-price plan-price-custom">Personalizado</div>
                            <ul class="plan-features">
                                <li><i class="bi bi-check2"></i> Por definir </li>
                                <li><i class="bi bi-check2"></i> Por definir</li>
                                <li><i class="bi bi-check2"></i> Por definir</li>
                                <li><i class="bi bi-check2"></i> Por definir</li>
                            </ul>
                            <a href="#contacto" class="btn plan-button plan-button-outline">Solicitar información</a>
                        </article>
                    </div>
                </div>
            </div>
        </section>

        <section id="contacto" class="py-5 min-vh-100">
            <div class="container">
                <div class="contact-wrapper">
                    <div class="contact-intro">
                        <span class="process-eyebrow">ESTAMOS PARA ACOMPAÑARTE</span>
                        <h2>Conversemos sobre cómo AvanzaTEA puede ayudarte</h2>
                        <p>Cuéntanos lo que necesitas y nuestro equipo te responderá para ayudarte a encontrar el plan ideal.</p>

                        <div class="contact-details">
                            <a href="mailto:hola@avanzatea.pe" class="contact-detail">
                                <span class="contact-detail-icon"><i class="bi bi-envelope"></i></span>
                                <span><strong>Escríbenos</strong><small>desarrollo@avanzatea.pe</small></span>
                            </a>
                            <a href="tel:+51 999 999 999" class="contact-detail">
                                <span class="contact-detail-icon"><i class="bi bi-telephone"></i></span>
                                <span><strong>Llámanos</strong><small>+51 999 999 999</small></span>
                            </a>
                            <div class="contact-detail">
                                <span class="contact-detail-icon"><i class="bi bi-clock"></i></span>
                                <span><strong>Horario de atención</strong><small>Lunes a viernes, 9:00 a.m. – 6:00 p.m.</small></span>
                            </div>
                        </div>
                    </div>

                    <form class="contact-form">
                        <div class="contact-form-heading">
                            <h3>Envíanos un mensaje</h3>
                            <p>Todos los campos son importantes para poder atenderte mejor.</p>
                        </div>
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label for="contact-name" class="form-label">Nombre completo</label>
                                <input id="contact-name" type="text" class="form-control" placeholder="Tu nombre">
                            </div>
                            <div class="col-md-6">
                                <label for="contact-email" class="form-label">Correo electrónico</label>
                                <input id="contact-email" type="email" class="form-control" placeholder="">
                            </div>
                            <div class="col-md-6">
                                <label for="contact-phone" class="form-label">Teléfono</label>
                                <input id="contact-phone" type="tel" class="form-control" placeholder="">
                            </div>
                            <div class="col-md-6">
                                <label for="contact-plan" class="form-label">Me interesa</label>
                                <select id="contact-plan" class="form-select">
                                    <option value="" selected disabled>Selecciona una opción</option>
                                    <option>Plan básico para familias</option>
                                    <option>Plan profesional</option>
                                    <option>Plan premium para centros y clínicas</option>
                                    <option>Más información sobre AvanzaTEA</option>
                                </select>
                            </div>
                            <div class="col-12">
                                <label for="contact-message" class="form-label">Mensaje</label>
                                <textarea id="contact-message" class="form-control" rows="4" placeholder="Cuéntanos cómo podemos ayudarte"></textarea>
                            </div>
                            <div class="col-12">
                                <button type="submit" class="btn contact-submit">Enviar mensaje <i class="bi bi-arrow-right"></i></button>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        </section>

         <footer class="simple-footer py-4">
            <div class="container d-flex flex-column flex-md-row justify-content-between align-items-center gap-3">

                <a class="navbar-brand brand-logo fs-5" href="#inicio">
                    <span class="brand-blue">Avanza</span><span class="brand-purple">TEA</span>
                </a>

                <ul class="nav gap-3">
                    <li class="nav-item"><a href="#inicio" class="nav-link p-0 text-secondary">Inicio</a></li>
                    <li class="nav-item"><a href="#funciones" class="nav-link p-0 text-secondary">Funciones</a></li>
                    <li class="nav-item"><a href="#funcionalidad" class="nav-link p-0 text-secondary">Como funciona</a></li>
                    <li class="nav-item"><a href="#planes" class="nav-link p-0 text-secondary">Planes</a></li>
                    <li class="nav-item"><a href="#contacto" class="nav-link p-0 text-secondary">Contacto</a></li>
                </ul>

                <p class="mb-0 text-secondary small">&copy; 2026 AvanzaTEA. Todos los derechos reservados.</p>

            </div>

        </footer>
    </main>
`

setupCounter(document.querySelector('#counter'))