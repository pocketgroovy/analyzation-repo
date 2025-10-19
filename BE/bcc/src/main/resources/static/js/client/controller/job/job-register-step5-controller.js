(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobRegisterStep5Controller',
        ['$scope', 'errorHandler', '$window', 'jobResource',
        function($scope, errorHandler, $window, jobResource) {

            var ctrl = this;

            ctrl.init = function () {
                jobResource.getListCastRandom({
                    tagId:528
                }, function (data) {
                    ctrl.castRandomList = data;
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

		    ctrl.yahoo_snippet_vars = function() {
		        var w = window;
		        w.yahoo_conversion_id = 1000400808;
		        w.yahoo_conversion_label = "yuUXCJfW3HMQkfjHkQM";
		        w.yahoo_conversion_value = 0;
		        w.yahoo_remarketing_only = false;
		    }
		    ctrl.yahoo_report_conversion = function() {
		    	ctrl.yahoo_snippet_vars();
		        window.yahoo_conversion_format = "3";
		        window.yahoo_is_call = true;
		        var opt = new Object();
		        var conv_handler = window['yahoo_trackConversion'];
		        console.log(typeof(conv_handler));
		        if (typeof(conv_handler) == 'function') {
		        	console.log(typeof(conv_handler));
		            conv_handler(opt);
		        }
		    }

        }
    ])
})();