(function(){
'use strict';

var app = angular.module('BijinApp');

  app.factory('jobListResource',["$resource",function($resource){
    return $resource('/cast/api/job/:id', { id:'@id' }, {
        getPage: { method:'GET', url:'/cast/api/job/:number/:size' }
    });
  }])
  .factory('offerListResource',["$resource",function($resource){
    return $resource('/cast/api/offer/:id', { id:'@id' }, {
        getPage: { method:'GET', url:'/cast/api/offer/:number/:size' },
        updateStatus: {
            method:'PUT',
            url:'/cast/api/offer/:id',
            id:'@id',
            params: {
                status: '@status'
            },
            headers: { 'Content-Type': undefined }
        }
    });
  }])
  .factory('offerRejectResource',['$resource',function($resource){
      return $resource('/cast/api/offer/reject',{},{
        addReject: {
            method: 'POST',
            url: '/cast/api/offer/reject',
            headers: {'Content-Type': undefined},
            transformRequest: function (data) {
                var formData = new FormData();
                var editData = angular.copy(data);
                formData.append("form", new Blob([angular.toJson(editData)], {type: "application/json"}));
                return formData;
            }
        }
      });
  }])
  .factory('popupResource',["$resource",function($resource){
	    return $resource('/cast/api/popup/:id', { id:'@id' }, {
	        updateStatus: {
	            method:'PUT',
	            url:'/cast/api/popup/:id',
	            id:'@id',
	            params: {
	                status: '@status'
	            },
	            headers: { 'Content-Type': undefined }
	        }
	    });
	  }])
  .factory('castResource',["$resource",function($resource){
    return $resource('/cast/api/auth', { }, {
        getAuth: { method:'GET', url:'/cast/api/auth' }
    });
  }])
  .factory('historyListResource',["$resource",function($resource){
    return $resource('/cast/api/subscriber/:id', { id:'@id' }, {
        getPage: { method:'GET', url:'/cast/api/subscriber/:number/:size' }
    });
  }])
  .factory('paymentHistoryResource',["$resource",function($resource){
      return $resource('/cast/api/payment-history/:id', { id:'@id' }, {
          getPage: { method:'GET', url:'/cast/api/payment-history/:number/:size' }
      });
  }])
  .factory('messageListLightResource',["$resource",function($resource){
    return $resource('/cast/api/message-light/:number/:size',{},{
        getPage: {method:'GET', url:'/cast/api/message-light/:number/:size' }
    })
  }])
  .factory('messageListResource',["$resource",function($resource){
    return $resource('/cast/api/message/detail/:id/:jobType', { id:'@id', jobType:'@jobType' }, {
        getPage: { method:'GET', url:'/cast/api/message/:number/:size' },
        edit: {
            method:'POST', 
            isArray:false, 
            url:'/cast/api/message/:id', 
            id:'@id', 
            transformRequest: function (data) {
                var formData = new FormData();

                var editData = angular.copy(data);
                delete editData.preview;

                ["img"].forEach(function (imageName) {
                    if (data[imageName]) {
                        formData.append("file", data[imageName]);
                    }
                    delete editData[imageName];
                });

                try{
                    formData.append("message", new Blob([angular.toJson(editData)], {type: "application/json"}));
                }
                catch(e){
                    window.BlobBuilder = window.BlobBuilder || 
                                         window.WebKitBlobBuilder || 
                                         window.MozBlobBuilder || 
                                         window.MSBlobBuilder;
                    if(e.name == 'TypeError' && window.BlobBuilder){
                        var bb = new BlobBuilder();
                        bb.append([angular.toJson(editData)]);

                        var postData = bb.getBlob('application/json');

                        formData.append("message", postData);
                    }
                    else if(e.name == "InvalidStateError"){
                        formData.append("message", new Blob( [angular.toJson(editData)], {type : "application/json"}));
                    }
                    else{
                    }
                }
                return formData;
            }, 
            headers: { 'Content-Type': undefined }
        }
    });
  }])
  .factory('checkCancelJobResource',["$resource",function($resource){
    return $resource('/cast/api/job/cancel/check',{}, {
        getPage: { method:'GET', url:'/cast/api/job/cancel/check/:jobId' },
    });
  }])
  .factory('offerMessageListResource',["$resource",function($resource){
    return $resource('/cast/api/offer-message/:id', { id:'@id' }, {
        getPage: { method:'GET', url:'/cast/api/offer-message/:number/:size' },
        edit: {
            method:'POST', 
            isArray:false, 
            url:'/cast/api/offer-message/:id', 
            id:'@id', 
            transformRequest: function (data) {
                var formData = new FormData();

                var editData = angular.copy(data);
                delete editData.preview;

                ["img"].forEach(function (imageName) {
                    if (data[imageName]) {
                        formData.append("file", data[imageName]);
                    }
                    delete editData[imageName];
                });

                try {
                    formData.append("message", new Blob([angular.toJson(editData)], { type: "application/json" }));
                } catch (e) {
                    window.BlobBuilder = window.BlobBuilder ||
                        window.WebKitBlobBuilder ||
                        window.MozBlobBuilder ||
                        window.MSBlobBuilder;
                    if (e.name == 'TypeError' && window.BlobBuilder) {
                        var bb = new BlobBuilder();
                        bb.append([angular.toJson(editData)]);

                        var postData = bb.getBlob('application/json');

                        formData.append("message", postData);
                    }
                    else if (e.name == "InvalidStateError") {
                        formData.append("message", new Blob([angular.toJson(editData)], { type: "application/json" }));
                    }
                    else {
                    }
                    }
                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            }
        });
      }])
      .factory('subscriberCheckResource',["$resource",function($resource){
        return $resource('/cast/api/job-input');
      }])
      .factory('subscriberResource',["$resource",function($resource){
            return $resource('/cast/api/subscriber/:id', { id:'@id' }, {
                edit: {
                    method:'POST', 
                    isArray:false, 
                    url:'/cast/api/subscriber/:id', 
                    id:'@id', 
                    transformRequest: function (data) {
                        var formData = new FormData();
    
                        var editData = angular.copy(data.subscriber);
                        delete editData.profileCode;
                        delete editData.preview1;
                        delete editData.preview2;
    
                        ["picture1", "picture2"].forEach(function (imageName) {
                            if (data.subscriber[imageName]) {
                                formData.append("file", data.subscriber[imageName]);
                            }
                            delete editData[imageName];
                        });
                        
                        formData.append("moviefile", data.movie);
    
                        try{
                            formData.append("subscriber", new Blob([angular.toJson(editData)], {type: "application/json"}));
                        }
                        catch(e){
                            window.BlobBuilder = window.BlobBuilder || 
                                                 window.WebKitBlobBuilder || 
                                                 window.MozBlobBuilder || 
                                                 window.MSBlobBuilder;
                            if(e.name == 'TypeError' && window.BlobBuilder){
                                var bb = new BlobBuilder();
                                bb.append([angular.toJson(editData)]);
    
                                var postData = bb.getBlob('application/json');
    
                                formData.append("subscriber", postData);
                            }
                            else if(e.name == "InvalidStateError"){
                                formData.append("subscriber", new Blob( [angular.toJson(editData)], {type : "application/json"}));
                            }
                            else{
                            }
                        }
                        return formData;
                    }, 
                    headers: { 'Content-Type': undefined }
                }
            });
        }])
        .factory('reportResource',["$resource",function($resource){
            return $resource('/cast/api/report/:id',{ id:'@id' }, {
                violation: {
                    method:'PUT',
                    url:'/cast/api/report/violation/:id',
                    id:'@id'
                }
            });
        }])
        .factory('noticeResource',["$resource",function($resource){
            return $resource('/cast/api/notice/',{
                getPage: { method:'GET', url:'/cast/api/job/:number/:size' }
            });
        }])
        .factory('bankResource',["$resource",function($resource){
            return $resource('/cast/api/bank/:id', { id:'@id' }, 
                     {
                         hasBank: { method: 'GET', url: '/cast/api/has_bank'}
                     });
        }])
        .factory('profileResource',["$resource",function($resource){
            return $resource('/cast/api/profile/');
        }])
        .factory('profileEditResource',["$resource",function($resource){
            return $resource('/cast/api/profile/edit/');
        }])
        .factory('invalidResource',["$resource",function($resource){
            return $resource('/cast/api/invalid/:id', { id:'@id' },{
                update: {
                    method:'PUT',
                    url:'/cast/api/invalid/:id',
                    id:'@id',
                    headers: { 'Content-Type': undefined }
                }
            });
        }])
        .factory('mailResource',["$resource",function($resource){
            return $resource('/cast/api/email/:id', { id:'@id' },{
                updateEmail: {
                    method:'PUT',
                        url:'/cast/api/email/:id',
                        id:'@id',
                        params: {
                        email: '@email'
                    }
                }
            });
        }])
        .factory('movieResource',["$resource",function($resource){
            return $resource('/cast/api/movie/:id', { id:'@id' },{
                updateMovie: {
                    method:'PUT',
                    url:'/cast/api/movie/:id',
                    id:'@id',
                    params: {
                        youtubeUrl: '@youtubeUrl'
                    }
                }
            });
        }])
    .factory('passwordChangeResource',["$resource",function($resource){
        return $resource('/cast/api/password', {password: '@password'});
    }])
    .factory('blogResource',["$resource",function($resource){
        return $resource('/cast/api/blog', {blogUrl: '@blogUrl'});
    }])
    .factory('paymentListResource',["$resource",function($resource){
      return $resource('/cast/api/payment/list/:id', { id:'@id' }, {
          getPage: { method:'GET', url:'/cast/api/payment/list/:number/:size' }
      });
    }])
    .factory('twitterResource',["$resource",function($resource){
        return $resource('/cast/api/twitter', { id:'@id' },{
        	signout: {
        		method:'PUT',
        		url:'/cast/api/twitter/signout',
                headers: { 'Content-Type': undefined }
        	}
        });
    }])
    .factory('instagramResource',["$resource",function($resource){
        return $resource('/cast/api/instagram/:id', { id:'@id' });
    }])
    .factory('castAcknowledgmentResource',["$resource",function($resource){
        return $resource('/cast/api/acknowledgment/:id', { id:'@id' },{
            update: {
                method:'PUT',
                url:'/cast/api/acknowledgment/:id',
                id:'@id',
                params: {
                    status: '@status'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }])
    .factory('paymentRecordResource',["$resource",function($resource){
        return $resource('/cast/api/payment/receipt/:id', { id:'@id' });
    }])
    .factory('profileRegist01Resource',["$resource",function($resource){
		return $resource('/cast/public/profile/register/regist/01/:id', { id:'@id'}, {
			regist: {
				method:'POST',
				url:'/cast/public/profile/register/regist/01/:id',
				id:'@id',
				params: {
					castGenre: '@castGenre',
                    sysId: '@sysId'
				},
				headers: { 'Content-Type': undefined }
			}
		});
    }])
    .factory('profileRegist02Resource',["$resource",function($resource){
		return $resource('/cast/public/profile/register/regist/02/:id', { id:'@id'}, {
			regist: {
				method:'POST',
				url:'/cast/public/profile/register/regist/02/:id',
				id:'@id',
				transformRequest: function (data) {
					var formData = new FormData();

					var editData = angular.copy(data.cast);
					delete editData.preview;

					if(data.sysId){
                        formData.append("sysId", new Blob([angular.toJson(data.sysId)], {type: "application/json"}));
                    }

					formData.append("form", new Blob([angular.toJson(editData)], {type: "application/json"}));
					return formData;
				},
				headers: { 'Content-Type': undefined }
			}
		});
    }])
    .factory('profileRegist03Resource',["$resource",function($resource){
    	return $resource('/cast/public/cast/register/:id', { id:'@id' }, {
			regist: {
				method:'POST',
				url:'/cast/public/cast/register/',
				transformRequest: function (data) {
					var formData = new FormData();

					var editData = angular.copy(data.cast);
					delete editData.preview;
                    console.log(data);

					formData.append("form", new Blob([angular.toJson(editData)], {type: "application/json"}));
					 for(var i = 0;i < data.images.length;i++){
						 formData.append("file",data.images[i],data.images[i].name);
						 formData.append("fileFullSize", data.fullImages[i]);
                     };
					return formData;
				},
				headers: { 'Content-Type': undefined }
			}
    	});
    }])
      .factory('profileRegistAllResource', ["$resource", function ($resource) {
          return $resource('/cast/public/cast/register/all/:id', {id: '@id'}, {
              register: {
                  method: 'POST',
                  url: '/cast/public/cast/register/all/',
                  transformRequest: function (data) {
                      let formData = new FormData();

                      let editData = angular.copy(data.cast);
                      delete editData.preview;

                      formData.append("form", new Blob([angular.toJson(editData)], {type: "application/json"}));
                      for (let i = 0; i < data.images.length; i++) {
                          formData.append("file", data.images[i], data.images[i].name);
                          formData.append("fileFullSize", data.fullImages[i]);
                      }
                      return formData;
                  },
                  headers: {'Content-Type': undefined}
              }
          });
      }])
    .factory('paymentRecordResource',["$resource",function($resource){
        return $resource('/cast/api/payment/receipt/:id', { id:'@id' }, {
            isExist: { method:'GET', url:'/cast/api/payment/receipt' }
        });
    }])
    .factory('productionResource',["$resource",function($resource){
        return $resource('/cast/api/production/icon',
        {id: '@id'},
        {
            get: {method: 'GET'}
        });
    }])
})();
